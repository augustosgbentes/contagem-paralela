package br.unifor.cpc;

import static org.jocl.CL.*;

import java.util.ArrayList;
import java.util.List;

import org.jocl.CL;
import org.jocl.CLException;
import org.jocl.Pointer;
import org.jocl.Sizeof;
import org.jocl.cl_command_queue;
import org.jocl.cl_context;
import org.jocl.cl_context_properties;
import org.jocl.cl_device_id;
import org.jocl.cl_kernel;
import org.jocl.cl_mem;
import org.jocl.cl_platform_id;
import org.jocl.cl_program;

public final class ParallelGPU implements AutoCloseable {
    static final String KERNEL_SOURCE = """
        inline int is_word_char(ushort c) {
            return (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9')
                || (c >= 0x00C0 && c <= 0x024F && c != 0x00D7 && c != 0x00F7);
        }

        __kernel void count_word(__global const ushort* text,
                                 const int n,
                                 __global const ushort* word,
                                 const int wlen,
                                 __global int* partial,
                                 __local int* scratch)
        {
            const int i   = get_global_id(0);
            const int lid = get_local_id(0);

            int hit = 0;
            if (i < n && i + wlen <= n && text[i] == word[0]
                    && (i == 0 || !is_word_char(text[i - 1]))) {
                hit = 1;
                for (int k = 1; k < wlen; k++) {
                    if (text[i + k] != word[k]) { hit = 0; break; }
                }
                if (hit && i + wlen < n && is_word_char(text[i + wlen])) {
                    hit = 0;
                }
            }

            scratch[lid] = hit;
            barrier(CLK_LOCAL_MEM_FENCE);
            for (int s = get_local_size(0) / 2; s > 0; s >>= 1) {
                if (lid < s) scratch[lid] += scratch[lid + s];
                barrier(CLK_LOCAL_MEM_FENCE);
            }

            if (lid == 0) partial[get_group_id(0)] = scratch[0];
        }
        """;

    public record Result(int count, double totalMs, double transferInMs,
                         double kernelMs, double transferOutMs, int localSize) { }

    private final cl_context context;
    private final cl_command_queue queue;
    private final cl_program program;
    private final cl_kernel kernel;
    private final cl_device_id device;
    private final String deviceName;
    private final boolean realGpu;
    private final int maxLocalSize;
    private final double setupMillis;

    public ParallelGPU() {
        long t0 = System.nanoTime();
        CL.setExceptionsEnabled(true);

        DeviceChoice choice = chooseDevice();
        this.device = choice.device;
        this.realGpu = choice.isGpu;
        this.deviceName = deviceString(device, CL_DEVICE_NAME).trim()
            + " (" + deviceString(device, CL_DEVICE_VENDOR).trim() + ")";

        cl_context_properties props = new cl_context_properties();
        props.addProperty(CL_CONTEXT_PLATFORM, choice.platform);
        context = clCreateContext(props, 1, new cl_device_id[] { device }, null, null, null);
        queue = createQueue(context, device);

        program = clCreateProgramWithSource(context, 1, new String[] { KERNEL_SOURCE }, null, null);
        try {
            clBuildProgram(program, 0, null, null, null, null);
        } catch (CLException e) {
            throw new IllegalStateException("Erro ao compilar o kernel:\n" + buildLog(), e);
        }
        kernel = clCreateKernel(program, "count_word", null);

        long[] kernelWg = new long[1];
        clGetKernelWorkGroupInfo(kernel, device, CL_KERNEL_WORK_GROUP_SIZE,
            Sizeof.size_t, Pointer.to(kernelWg), null);
        this.maxLocalSize = (int) Math.min(kernelWg[0], 1024);

        this.setupMillis = (System.nanoTime() - t0) / 1e6;
    }

    @SuppressWarnings("deprecation")
    private static cl_command_queue createQueue(cl_context ctx, cl_device_id dev) {
        return clCreateCommandQueue(ctx, dev, 0, null);
    }

    public Result count(char[] text, char[] word) {
        return count(text, word, 256);
    }

    public Result count(char[] text, char[] word, int requestedLocal) {
        final int n = text.length;
        if (n == 0) return new Result(0, 0, 0, 0, 0, requestedLocal);

        int local = Integer.highestOneBit(Math.max(1, Math.min(requestedLocal, maxLocalSize)));
        long global = ((long) n + local - 1) / local * local;
        int groups = (int) (global / local);

        long t0 = System.nanoTime();

        cl_mem textMem = clCreateBuffer(context, CL_MEM_READ_ONLY, (long) Sizeof.cl_short * n, null, null);
        cl_mem wordMem = clCreateBuffer(context, CL_MEM_READ_ONLY, (long) Sizeof.cl_short * word.length, null, null);
        cl_mem partialMem = clCreateBuffer(context, CL_MEM_WRITE_ONLY, (long) Sizeof.cl_int * groups, null, null);
        try {
            clEnqueueWriteBuffer(queue, textMem, CL_TRUE, 0, (long) Sizeof.cl_short * n,
                Pointer.to(text), 0, null, null);
            clEnqueueWriteBuffer(queue, wordMem, CL_TRUE, 0, (long) Sizeof.cl_short * word.length,
                Pointer.to(word), 0, null, null);
            long t1 = System.nanoTime();

            clSetKernelArg(kernel, 0, Sizeof.cl_mem, Pointer.to(textMem));
            clSetKernelArg(kernel, 1, Sizeof.cl_int, Pointer.to(new int[] { n }));
            clSetKernelArg(kernel, 2, Sizeof.cl_mem, Pointer.to(wordMem));
            clSetKernelArg(kernel, 3, Sizeof.cl_int, Pointer.to(new int[] { word.length }));
            clSetKernelArg(kernel, 4, Sizeof.cl_mem, Pointer.to(partialMem));
            clSetKernelArg(kernel, 5, (long) Sizeof.cl_int * local, null);
            clEnqueueNDRangeKernel(queue, kernel, 1, null,
                new long[] { global }, new long[] { local }, 0, null, null);
            clFinish(queue);
            long t2 = System.nanoTime();

            int[] partial = new int[groups];
            clEnqueueReadBuffer(queue, partialMem, CL_TRUE, 0, (long) Sizeof.cl_int * groups,
                Pointer.to(partial), 0, null, null);
            int total = 0;
            for (int p : partial) total += p;
            long t3 = System.nanoTime();

            return new Result(total, (t3 - t0) / 1e6, (t1 - t0) / 1e6,
                (t2 - t1) / 1e6, (t3 - t2) / 1e6, local);
        } finally {
            clReleaseMemObject(textMem);
            clReleaseMemObject(wordMem);
            clReleaseMemObject(partialMem);
        }
    }

    public String deviceName() { return deviceName; }

    public boolean isRealGpu() { return realGpu; }

    public double setupMillis() { return setupMillis; }

    public int maxLocalSize() { return maxLocalSize; }

    @Override
    public void close() {
        clReleaseKernel(kernel);
        clReleaseProgram(program);
        clReleaseCommandQueue(queue);
        clReleaseContext(context);
    }

    private record DeviceChoice(cl_platform_id platform, cl_device_id device, boolean isGpu) { }

    private static DeviceChoice chooseDevice() {
        int[] num = new int[1];
        clGetPlatformIDs(0, null, num);
        if (num[0] == 0) {
            throw new IllegalStateException("Nenhuma plataforma OpenCL encontrada. "
                + "Instale/atualize o driver da placa de vídeo.");
        }
        cl_platform_id[] platforms = new cl_platform_id[num[0]];
        clGetPlatformIDs(platforms.length, platforms, null);

        List<DeviceChoice> all = new ArrayList<>();
        for (cl_platform_id p : platforms) {
            for (cl_device_id d : devicesOf(p, CL_DEVICE_TYPE_ALL)) {
                long[] type = new long[1];
                clGetDeviceInfo(d, CL_DEVICE_TYPE, Sizeof.cl_long, Pointer.to(type), null);
                all.add(new DeviceChoice(p, d, (type[0] & CL_DEVICE_TYPE_GPU) != 0));
            }
        }
        if (all.isEmpty()) throw new IllegalStateException("Nenhum dispositivo OpenCL encontrado.");

        String forced = System.getProperty("gpu.device");
        if (forced != null) return all.get(Integer.parseInt(forced));

        DeviceChoice best = null;
        long bestScore = -1;
        for (DeviceChoice c : all) {
            if (!c.isGpu) continue;
            int[] unified = new int[1];
            clGetDeviceInfo(c.device, CL_DEVICE_HOST_UNIFIED_MEMORY, Sizeof.cl_int, Pointer.to(unified), null);
            int[] units = new int[1];
            clGetDeviceInfo(c.device, CL_DEVICE_MAX_COMPUTE_UNITS, Sizeof.cl_int, Pointer.to(units), null);
            long score = (unified[0] == 0 ? 1_000_000L : 0) + units[0];
            if (score > bestScore) { bestScore = score; best = c; }
        }
        return best != null ? best : all.get(0);
    }

    private static List<cl_device_id> devicesOf(cl_platform_id p, long type) {
        List<cl_device_id> list = new ArrayList<>();
        try {
            int[] n = new int[1];
            clGetDeviceIDs(p, type, 0, null, n);
            cl_device_id[] ds = new cl_device_id[n[0]];
            clGetDeviceIDs(p, type, n[0], ds, null);
            list.addAll(List.of(ds));
        } catch (CLException e) {
        }
        return list;
    }

    public static List<String> listDevices() {
        CL.setExceptionsEnabled(true);
        List<String> out = new ArrayList<>();
        int[] num = new int[1];
        clGetPlatformIDs(0, null, num);
        cl_platform_id[] platforms = new cl_platform_id[num[0]];
        clGetPlatformIDs(platforms.length, platforms, null);
        int idx = 0;
        for (cl_platform_id p : platforms) {
            for (cl_device_id d : devicesOf(p, CL_DEVICE_TYPE_ALL)) {
                out.add("[" + (idx++) + "] " + deviceString(d, CL_DEVICE_NAME).trim()
                    + " - " + deviceString(d, CL_DEVICE_VERSION).trim());
            }
        }
        return out;
    }

    private static String deviceString(cl_device_id d, int param) {
        long[] size = new long[1];
        clGetDeviceInfo(d, param, 0, null, size);
        byte[] buf = new byte[(int) size[0]];
        clGetDeviceInfo(d, param, buf.length, Pointer.to(buf), null);
        return new String(buf, 0, Math.max(0, buf.length - 1));
    }

    private String buildLog() {
        long[] size = new long[1];
        clGetProgramBuildInfo(program, device, CL_PROGRAM_BUILD_LOG, 0, null, size);
        byte[] buf = new byte[(int) size[0]];
        clGetProgramBuildInfo(program, device, CL_PROGRAM_BUILD_LOG, buf.length, Pointer.to(buf), null);
        return new String(buf);
    }
}
