## Tempo médio por método (palavra "the")

| Texto | Caracteres | Ocorrências | SerialCPU (ms) | ParallelCPU 8 threads (ms) | Melhor ParallelCPU (ms) | ParallelGPU (ms) | Speedup CPU | Speedup GPU |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dracula | 881 K | 8104 | 3.52 ± 0.37 | 1.53 ± 0.24 | 1.22 ± 0.25 (16t) | 1.19 ± 0.15 | 2.89× | 2.95× |
| MobyDick | 1.3 M | 14727 | 4.46 ± 0.28 | 2.06 ± 0.30 | 1.78 ± 0.17 (16t) | 1.83 ± 0.19 | 2.50× | 2.43× |
| DonQuixote | 2.2 M | 188 | 9.43 ± 0.96 | 2.41 ± 0.64 | 2.16 ± 0.31 (16t) | 1.69 ± 0.05 | 4.36× | 5.57× |
| Todos×4 | 17.2 M | 92076 | 58.36 ± 4.54 | 18.84 ± 2.31 | 18.84 ± 2.31 (8t) | 12.46 ± 0.77 | 3.10× | 4.68× |
| Todos×16 | 69.0 M | 368304 | 273.13 ± 9.91 | 66.60 ± 12.58 | 57.41 ± 1.94 (16t) | 48.58 ± 7.96 | 4.76× | 5.62× |

## Todas as configurações

| Texto | Palavra | Método | Config. | Ocorrências | Média (ms) | Desvio (ms) | CV (%) | IC 95% (ms) | Speedup |
|---|---|---|---|---:|---:|---:|---:|---|---:|
| Dracula | the | SerialCPU | 1 thread | 8104 | 3.520 | 0.367 | 10.4 | 3.257 – 3.782 | 1.00× |
| Dracula | the | ParallelCPU | 1 thread | 8104 | 3.987 | 0.661 | 16.6 | 3.515 – 4.460 | 0.88× |
| Dracula | the | ParallelCPU | 2 threads | 8104 | 3.098 | 0.407 | 13.1 | 2.807 – 3.390 | 1.14× |
| Dracula | the | ParallelCPU | 4 threads | 8104 | 1.582 | 0.154 | 9.7 | 1.472 – 1.691 | 2.23× |
| Dracula | the | ParallelCPU | 8 threads | 8104 | 1.525 | 0.244 | 16.0 | 1.350 – 1.700 | 2.31× |
| Dracula | the | ParallelCPU | 16 threads | 8104 | 1.218 | 0.248 | 20.4 | 1.041 – 1.396 | 2.89× |
| Dracula | the | ParallelGPU | local 32 | 8104 | 1.500 | 0.261 | 17.4 | 1.313 – 1.687 | 2.35× |
| Dracula | the | ParallelGPU | local 64 | 8104 | 1.192 | 0.146 | 12.2 | 1.088 – 1.297 | 2.95× |
| Dracula | the | ParallelGPU | local 128 | 8104 | 1.680 | 0.606 | 36.1 | 1.247 – 2.114 | 2.09× |
| Dracula | the | ParallelGPU | local 256 | 8104 | 1.795 | 0.783 | 43.6 | 1.234 – 2.355 | 1.96× |
| Dracula | que | SerialCPU | 1 thread | 0 | 3.862 | 0.378 | 9.8 | 3.591 – 4.132 | 1.00× |
| Dracula | que | ParallelCPU | 1 thread | 0 | 3.907 | 0.432 | 11.0 | 3.599 – 4.216 | 0.99× |
| Dracula | que | ParallelCPU | 2 threads | 0 | 2.225 | 0.231 | 10.4 | 2.060 – 2.390 | 1.74× |
| Dracula | que | ParallelCPU | 4 threads | 0 | 1.478 | 0.211 | 14.3 | 1.327 – 1.630 | 2.61× |
| Dracula | que | ParallelCPU | 8 threads | 0 | 1.381 | 0.310 | 22.5 | 1.159 – 1.603 | 2.80× |
| Dracula | que | ParallelCPU | 16 threads | 0 | 1.560 | 0.465 | 29.8 | 1.228 – 1.892 | 2.48× |
| Dracula | que | ParallelGPU | local 32 | 0 | 1.226 | 0.259 | 21.2 | 1.040 – 1.411 | 3.15× |
| Dracula | que | ParallelGPU | local 64 | 0 | 1.264 | 0.235 | 18.6 | 1.096 – 1.432 | 3.06× |
| Dracula | que | ParallelGPU | local 128 | 0 | 1.145 | 0.252 | 22.0 | 0.965 – 1.325 | 3.37× |
| Dracula | que | ParallelGPU | local 256 | 0 | 1.166 | 0.240 | 20.5 | 0.995 – 1.337 | 3.31× |
| MobyDick | the | SerialCPU | 1 thread | 14727 | 4.460 | 0.278 | 6.2 | 4.260 – 4.659 | 1.00× |
| MobyDick | the | ParallelCPU | 1 thread | 14727 | 4.633 | 0.593 | 12.8 | 4.208 – 5.057 | 0.96× |
| MobyDick | the | ParallelCPU | 2 threads | 14727 | 3.241 | 0.496 | 15.3 | 2.886 – 3.596 | 1.38× |
| MobyDick | the | ParallelCPU | 4 threads | 14727 | 2.153 | 0.393 | 18.2 | 1.872 – 2.434 | 2.07× |
| MobyDick | the | ParallelCPU | 8 threads | 14727 | 2.057 | 0.300 | 14.6 | 1.842 – 2.271 | 2.17× |
| MobyDick | the | ParallelCPU | 16 threads | 14727 | 1.782 | 0.168 | 9.4 | 1.662 – 1.903 | 2.50× |
| MobyDick | the | ParallelGPU | local 32 | 14727 | 2.313 | 0.838 | 36.2 | 1.714 – 2.913 | 1.93× |
| MobyDick | the | ParallelGPU | local 64 | 14727 | 1.832 | 0.193 | 10.6 | 1.693 – 1.970 | 2.43× |
| MobyDick | the | ParallelGPU | local 128 | 14727 | 2.223 | 0.253 | 11.4 | 2.042 – 2.404 | 2.01× |
| MobyDick | the | ParallelGPU | local 256 | 14727 | 2.203 | 0.348 | 15.8 | 1.954 – 2.452 | 2.02× |
| MobyDick | que | SerialCPU | 1 thread | 0 | 4.341 | 0.617 | 14.2 | 3.900 – 4.782 | 1.00× |
| MobyDick | que | ParallelCPU | 1 thread | 0 | 3.801 | 0.244 | 6.4 | 3.626 – 3.976 | 1.14× |
| MobyDick | que | ParallelCPU | 2 threads | 0 | 2.556 | 0.573 | 22.4 | 2.146 – 2.966 | 1.70× |
| MobyDick | que | ParallelCPU | 4 threads | 0 | 1.712 | 0.148 | 8.6 | 1.606 – 1.817 | 2.54× |
| MobyDick | que | ParallelCPU | 8 threads | 0 | 1.841 | 0.137 | 7.4 | 1.744 – 1.939 | 2.36× |
| MobyDick | que | ParallelCPU | 16 threads | 0 | 1.343 | 0.350 | 26.0 | 1.093 – 1.593 | 3.23× |
| MobyDick | que | ParallelGPU | local 32 | 0 | 1.486 | 0.208 | 14.0 | 1.337 – 1.635 | 2.92× |
| MobyDick | que | ParallelGPU | local 64 | 0 | 2.460 | 1.202 | 48.8 | 1.601 – 3.320 | 1.76× |
| MobyDick | que | ParallelGPU | local 128 | 0 | 3.388 | 1.219 | 36.0 | 2.516 – 4.259 | 1.28× |
| MobyDick | que | ParallelGPU | local 256 | 0 | 2.523 | 0.670 | 26.6 | 2.043 – 3.002 | 1.72× |
| DonQuixote | the | SerialCPU | 1 thread | 188 | 9.428 | 0.960 | 10.2 | 8.741 – 10.115 | 1.00× |
| DonQuixote | the | ParallelCPU | 1 thread | 188 | 8.485 | 1.190 | 14.0 | 7.634 – 9.336 | 1.11× |
| DonQuixote | the | ParallelCPU | 2 threads | 188 | 4.166 | 0.644 | 15.5 | 3.705 – 4.626 | 2.26× |
| DonQuixote | the | ParallelCPU | 4 threads | 188 | 3.333 | 0.262 | 7.9 | 3.146 – 3.521 | 2.83× |
| DonQuixote | the | ParallelCPU | 8 threads | 188 | 2.409 | 0.635 | 26.4 | 1.954 – 2.863 | 3.91× |
| DonQuixote | the | ParallelCPU | 16 threads | 188 | 2.163 | 0.311 | 14.4 | 1.940 – 2.385 | 4.36× |
| DonQuixote | the | ParallelGPU | local 32 | 188 | 1.958 | 0.109 | 5.6 | 1.880 – 2.035 | 4.82× |
| DonQuixote | the | ParallelGPU | local 64 | 188 | 1.883 | 0.122 | 6.5 | 1.795 – 1.970 | 5.01× |
| DonQuixote | the | ParallelGPU | local 128 | 188 | 1.693 | 0.046 | 2.7 | 1.660 – 1.726 | 5.57× |
| DonQuixote | the | ParallelGPU | local 256 | 188 | 1.757 | 0.120 | 6.8 | 1.671 – 1.842 | 5.37× |
| DonQuixote | que | SerialCPU | 1 thread | 20769 | 8.981 | 0.658 | 7.3 | 8.510 – 9.452 | 1.00× |
| DonQuixote | que | ParallelCPU | 1 thread | 20769 | 7.948 | 1.012 | 12.7 | 7.225 – 8.672 | 1.13× |
| DonQuixote | que | ParallelCPU | 2 threads | 20769 | 5.204 | 0.514 | 9.9 | 4.836 – 5.572 | 1.73× |
| DonQuixote | que | ParallelCPU | 4 threads | 20769 | 3.562 | 0.414 | 11.6 | 3.265 – 3.858 | 2.52× |
| DonQuixote | que | ParallelCPU | 8 threads | 20769 | 2.256 | 0.528 | 23.4 | 1.878 – 2.634 | 3.98× |
| DonQuixote | que | ParallelCPU | 16 threads | 20769 | 2.144 | 0.258 | 12.0 | 1.959 – 2.328 | 4.19× |
| DonQuixote | que | ParallelGPU | local 32 | 20769 | 1.995 | 0.119 | 6.0 | 1.910 – 2.079 | 4.50× |
| DonQuixote | que | ParallelGPU | local 64 | 20769 | 2.061 | 0.212 | 10.3 | 1.910 – 2.213 | 4.36× |
| DonQuixote | que | ParallelGPU | local 128 | 20769 | 1.771 | 0.061 | 3.4 | 1.728 – 1.815 | 5.07× |
| DonQuixote | que | ParallelGPU | local 256 | 20769 | 1.880 | 0.330 | 17.6 | 1.644 – 2.116 | 4.78× |
| Todos×4 | the | SerialCPU | 1 thread | 92076 | 58.362 | 4.541 | 7.8 | 55.113 – 61.610 | 1.00× |
| Todos×4 | the | ParallelCPU | 1 thread | 92076 | 68.619 | 7.270 | 10.6 | 63.419 – 73.819 | 0.85× |
| Todos×4 | the | ParallelCPU | 2 threads | 92076 | 34.567 | 3.194 | 9.2 | 32.283 – 36.852 | 1.69× |
| Todos×4 | the | ParallelCPU | 4 threads | 92076 | 23.578 | 1.566 | 6.6 | 22.458 – 24.698 | 2.48× |
| Todos×4 | the | ParallelCPU | 8 threads | 92076 | 18.838 | 2.312 | 12.3 | 17.184 – 20.492 | 3.10× |
| Todos×4 | the | ParallelCPU | 16 threads | 92076 | 24.106 | 6.229 | 25.8 | 19.651 – 28.562 | 2.42× |
| Todos×4 | the | ParallelGPU | local 32 | 92076 | 24.128 | 6.642 | 27.5 | 19.377 – 28.879 | 2.42× |
| Todos×4 | the | ParallelGPU | local 64 | 92076 | 15.486 | 1.780 | 11.5 | 14.212 – 16.759 | 3.77× |
| Todos×4 | the | ParallelGPU | local 128 | 92076 | 12.463 | 0.771 | 6.2 | 11.912 – 13.015 | 4.68× |
| Todos×4 | the | ParallelGPU | local 256 | 92076 | 13.355 | 1.551 | 11.6 | 12.245 – 14.464 | 4.37× |
| Todos×4 | que | SerialCPU | 1 thread | 83076 | 70.202 | 5.214 | 7.4 | 66.472 – 73.932 | 1.00× |
| Todos×4 | que | ParallelCPU | 1 thread | 83076 | 66.362 | 6.315 | 9.5 | 61.844 – 70.879 | 1.06× |
| Todos×4 | que | ParallelCPU | 2 threads | 83076 | 43.639 | 5.136 | 11.8 | 39.965 – 47.312 | 1.61× |
| Todos×4 | que | ParallelCPU | 4 threads | 83076 | 29.185 | 6.343 | 21.7 | 24.647 – 33.722 | 2.41× |
| Todos×4 | que | ParallelCPU | 8 threads | 83076 | 21.450 | 2.577 | 12.0 | 19.607 – 23.293 | 3.27× |
| Todos×4 | que | ParallelCPU | 16 threads | 83076 | 17.313 | 1.637 | 9.5 | 16.142 – 18.485 | 4.05× |
| Todos×4 | que | ParallelGPU | local 32 | 83076 | 16.064 | 0.806 | 5.0 | 15.487 – 16.640 | 4.37× |
| Todos×4 | que | ParallelGPU | local 64 | 83076 | 11.671 | 0.857 | 7.3 | 11.058 – 12.284 | 6.01× |
| Todos×4 | que | ParallelGPU | local 128 | 83076 | 13.021 | 0.682 | 5.2 | 12.533 – 13.509 | 5.39× |
| Todos×4 | que | ParallelGPU | local 256 | 83076 | 12.101 | 0.438 | 3.6 | 11.787 – 12.414 | 5.80× |
| Todos×16 | the | SerialCPU | 1 thread | 368304 | 273.126 | 9.906 | 3.6 | 266.041 – 280.212 | 1.00× |
| Todos×16 | the | ParallelCPU | 1 thread | 368304 | 323.386 | 67.184 | 20.8 | 275.328 – 371.443 | 0.84× |
| Todos×16 | the | ParallelCPU | 2 threads | 368304 | 151.656 | 6.481 | 4.3 | 147.020 – 156.291 | 1.80× |
| Todos×16 | the | ParallelCPU | 4 threads | 368304 | 120.067 | 19.744 | 16.4 | 105.944 – 134.190 | 2.27× |
| Todos×16 | the | ParallelCPU | 8 threads | 368304 | 66.604 | 12.584 | 18.9 | 57.603 – 75.606 | 4.10× |
| Todos×16 | the | ParallelCPU | 16 threads | 368304 | 57.412 | 1.937 | 3.4 | 56.026 – 58.797 | 4.76× |
| Todos×16 | the | ParallelGPU | local 32 | 368304 | 56.441 | 8.445 | 15.0 | 50.401 – 62.482 | 4.84× |
| Todos×16 | the | ParallelGPU | local 64 | 368304 | 57.177 | 3.945 | 6.9 | 54.355 – 59.998 | 4.78× |
| Todos×16 | the | ParallelGPU | local 128 | 368304 | 58.853 | 6.612 | 11.2 | 54.124 – 63.582 | 4.64× |
| Todos×16 | the | ParallelGPU | local 256 | 368304 | 48.578 | 7.962 | 16.4 | 42.883 – 54.273 | 5.62× |
| Todos×16 | que | SerialCPU | 1 thread | 332304 | 285.957 | 28.134 | 9.8 | 265.833 – 306.081 | 1.00× |
| Todos×16 | que | ParallelCPU | 1 thread | 332304 | 275.415 | 25.851 | 9.4 | 256.923 – 293.906 | 1.04× |
| Todos×16 | que | ParallelCPU | 2 threads | 332304 | 157.168 | 11.012 | 7.0 | 149.291 – 165.045 | 1.82× |
| Todos×16 | que | ParallelCPU | 4 threads | 332304 | 87.742 | 5.359 | 6.1 | 83.909 – 91.575 | 3.26× |
| Todos×16 | que | ParallelCPU | 8 threads | 332304 | 66.578 | 10.270 | 15.4 | 59.232 – 73.924 | 4.30× |
| Todos×16 | que | ParallelCPU | 16 threads | 332304 | 62.228 | 5.302 | 8.5 | 58.436 – 66.021 | 4.60× |
| Todos×16 | que | ParallelGPU | local 32 | 332304 | 47.412 | 3.545 | 7.5 | 44.877 – 49.948 | 6.03× |
| Todos×16 | que | ParallelGPU | local 64 | 332304 | 47.358 | 6.863 | 14.5 | 42.448 – 52.267 | 6.04× |
| Todos×16 | que | ParallelGPU | local 128 | 332304 | 47.250 | 7.535 | 15.9 | 41.860 – 52.639 | 6.05× |
| Todos×16 | que | ParallelGPU | local 256 | 332304 | 48.640 | 6.423 | 13.2 | 44.046 – 53.235 | 5.88× |
