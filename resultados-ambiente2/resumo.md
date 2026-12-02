## Tempo médio por método (palavra "the")

| Texto | Caracteres | Ocorrências | SerialCPU (ms) | ParallelCPU 2 threads (ms) | Melhor ParallelCPU (ms) | ParallelGPU (ms) | Speedup CPU | Speedup GPU |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dracula | 881 K | 8104 | 2.60 ± 0.04 | 1.98 ± 0.55 | 1.90 ± 0.25 (8t) | 3.91 ± 0.08 | 1.37× | 0.66× |
| MobyDick | 1.3 M | 14727 | 3.63 ± 0.01 | 3.33 ± 1.28 | 2.26 ± 0.52 (16t) | 7.11 ± 2.43 | 1.60× | 0.51× |
| DonQuixote | 2.2 M | 188 | 6.60 ± 0.12 | 3.92 ± 1.12 | 3.63 ± 0.63 (4t) | 8.36 ± 0.14 | 1.82× | 0.79× |
| Todos×4 | 17.2 M | 92076 | 51.85 ± 0.78 | 25.28 ± 0.23 | 25.28 ± 0.23 (2t) | 64.96 ± 9.18 | 2.05× | 0.80× |
| Todos×16 | 69.0 M | 368304 | 213.23 ± 13.95 | 104.14 ± 1.08 | 104.14 ± 1.08 (2t) | 288.38 ± 8.82 | 2.05× | 0.74× |

## Todas as configurações

| Texto | Palavra | Método | Config. | Ocorrências | Média (ms) | Desvio (ms) | CV (%) | IC 95% (ms) | Speedup |
|---|---|---|---|---:|---:|---:|---:|---|---:|
| Dracula | the | SerialCPU | 1 thread | 8104 | 2.601 | 0.044 | 1.7 | 2.569 – 2.632 | 1.00× |
| Dracula | the | ParallelCPU | 1 thread | 8104 | 3.107 | 0.357 | 11.5 | 2.852 – 3.363 | 0.84× |
| Dracula | the | ParallelCPU | 2 threads | 8104 | 1.983 | 0.548 | 27.6 | 1.591 – 2.375 | 1.31× |
| Dracula | the | ParallelCPU | 4 threads | 8104 | 2.034 | 0.694 | 34.1 | 1.537 – 2.531 | 1.28× |
| Dracula | the | ParallelCPU | 8 threads | 8104 | 1.902 | 0.250 | 13.2 | 1.723 – 2.081 | 1.37× |
| Dracula | the | ParallelCPU | 16 threads | 8104 | 2.503 | 0.716 | 28.6 | 1.990 – 3.015 | 1.04× |
| Dracula | the | ParallelGPU | local 32 | 8104 | 6.029 | 1.597 | 26.5 | 4.886 – 7.171 | 0.43× |
| Dracula | the | ParallelGPU | local 64 | 8104 | 3.911 | 0.079 | 2.0 | 3.855 – 3.967 | 0.66× |
| Dracula | the | ParallelGPU | local 128 | 8104 | 3.942 | 0.316 | 8.0 | 3.716 – 4.168 | 0.66× |
| Dracula | the | ParallelGPU | local 256 | 8104 | 4.190 | 0.953 | 22.7 | 3.508 – 4.871 | 0.62× |
| Dracula | que | SerialCPU | 1 thread | 0 | 2.582 | 0.031 | 1.2 | 2.561 – 2.604 | 1.00× |
| Dracula | que | ParallelCPU | 1 thread | 0 | 2.897 | 0.484 | 16.7 | 2.550 – 3.243 | 0.89× |
| Dracula | que | ParallelCPU | 2 threads | 0 | 1.675 | 0.513 | 30.6 | 1.308 – 2.042 | 1.54× |
| Dracula | que | ParallelCPU | 4 threads | 0 | 2.074 | 0.576 | 27.7 | 1.663 – 2.486 | 1.24× |
| Dracula | que | ParallelCPU | 8 threads | 0 | 1.861 | 0.411 | 22.1 | 1.567 – 2.155 | 1.39× |
| Dracula | que | ParallelCPU | 16 threads | 0 | 2.091 | 0.518 | 24.8 | 1.720 – 2.461 | 1.24× |
| Dracula | que | ParallelGPU | local 32 | 0 | 4.599 | 1.443 | 31.4 | 3.567 – 5.631 | 0.56× |
| Dracula | que | ParallelGPU | local 64 | 0 | 5.255 | 1.521 | 28.9 | 4.167 – 6.343 | 0.49× |
| Dracula | que | ParallelGPU | local 128 | 0 | 5.570 | 2.068 | 37.1 | 4.091 – 7.049 | 0.46× |
| Dracula | que | ParallelGPU | local 256 | 0 | 4.376 | 0.898 | 20.5 | 3.734 – 5.018 | 0.59× |
| MobyDick | the | SerialCPU | 1 thread | 14727 | 3.625 | 0.013 | 0.4 | 3.616 – 3.635 | 1.00× |
| MobyDick | the | ParallelCPU | 1 thread | 14727 | 3.601 | 0.114 | 3.2 | 3.519 – 3.683 | 1.01× |
| MobyDick | the | ParallelCPU | 2 threads | 14727 | 3.334 | 1.279 | 38.4 | 2.419 – 4.249 | 1.09× |
| MobyDick | the | ParallelCPU | 4 threads | 14727 | 2.864 | 0.747 | 26.1 | 2.330 – 3.398 | 1.27× |
| MobyDick | the | ParallelCPU | 8 threads | 14727 | 2.807 | 0.933 | 33.2 | 2.139 – 3.474 | 1.29× |
| MobyDick | the | ParallelCPU | 16 threads | 14727 | 2.261 | 0.520 | 23.0 | 1.888 – 2.633 | 1.60× |
| MobyDick | the | ParallelGPU | local 32 | 14727 | 7.112 | 2.428 | 34.1 | 5.375 – 8.849 | 0.51× |
| MobyDick | the | ParallelGPU | local 64 | 14727 | 9.641 | 2.249 | 23.3 | 8.032 – 11.249 | 0.38× |
| MobyDick | the | ParallelGPU | local 128 | 14727 | 9.231 | 1.917 | 20.8 | 7.860 – 10.602 | 0.39× |
| MobyDick | the | ParallelGPU | local 256 | 14727 | 8.734 | 1.903 | 21.8 | 7.373 – 10.096 | 0.42× |
| MobyDick | que | SerialCPU | 1 thread | 0 | 3.598 | 0.094 | 2.6 | 3.531 – 3.665 | 1.00× |
| MobyDick | que | ParallelCPU | 1 thread | 0 | 3.512 | 0.060 | 1.7 | 3.470 – 3.555 | 1.02× |
| MobyDick | que | ParallelCPU | 2 threads | 0 | 1.886 | 0.112 | 5.9 | 1.806 – 1.966 | 1.91× |
| MobyDick | que | ParallelCPU | 4 threads | 0 | 1.868 | 0.047 | 2.5 | 1.834 – 1.901 | 1.93× |
| MobyDick | que | ParallelCPU | 8 threads | 0 | 2.432 | 0.574 | 23.6 | 2.021 – 2.843 | 1.48× |
| MobyDick | que | ParallelCPU | 16 threads | 0 | 2.314 | 0.768 | 33.2 | 1.765 – 2.864 | 1.55× |
| MobyDick | que | ParallelGPU | local 32 | 0 | 5.928 | 1.347 | 22.7 | 4.964 – 6.891 | 0.61× |
| MobyDick | que | ParallelGPU | local 64 | 0 | 7.877 | 1.891 | 24.0 | 6.524 – 9.229 | 0.46× |
| MobyDick | que | ParallelGPU | local 128 | 0 | 8.740 | 2.909 | 33.3 | 6.658 – 10.821 | 0.41× |
| MobyDick | que | ParallelGPU | local 256 | 0 | 7.466 | 2.136 | 28.6 | 5.938 – 8.994 | 0.48× |
| DonQuixote | the | SerialCPU | 1 thread | 188 | 6.599 | 0.120 | 1.8 | 6.512 – 6.685 | 1.00× |
| DonQuixote | the | ParallelCPU | 1 thread | 188 | 6.914 | 0.570 | 8.2 | 6.507 – 7.322 | 0.95× |
| DonQuixote | the | ParallelCPU | 2 threads | 188 | 3.917 | 1.122 | 28.6 | 3.114 – 4.719 | 1.68× |
| DonQuixote | the | ParallelCPU | 4 threads | 188 | 3.626 | 0.627 | 17.3 | 3.177 – 4.074 | 1.82× |
| DonQuixote | the | ParallelCPU | 8 threads | 188 | 3.959 | 0.782 | 19.8 | 3.399 – 4.518 | 1.67× |
| DonQuixote | the | ParallelCPU | 16 threads | 188 | 4.063 | 0.946 | 23.3 | 3.386 – 4.740 | 1.62× |
| DonQuixote | the | ParallelGPU | local 32 | 188 | 11.210 | 2.758 | 24.6 | 9.237 – 13.183 | 0.59× |
| DonQuixote | the | ParallelGPU | local 64 | 188 | 13.283 | 2.333 | 17.6 | 11.614 – 14.952 | 0.50× |
| DonQuixote | the | ParallelGPU | local 128 | 188 | 11.315 | 3.231 | 28.6 | 9.004 – 13.625 | 0.58× |
| DonQuixote | the | ParallelGPU | local 256 | 188 | 8.361 | 0.140 | 1.7 | 8.261 – 8.461 | 0.79× |
| DonQuixote | que | SerialCPU | 1 thread | 20769 | 6.676 | 0.065 | 1.0 | 6.629 – 6.723 | 1.00× |
| DonQuixote | que | ParallelCPU | 1 thread | 20769 | 6.737 | 0.030 | 0.4 | 6.715 – 6.758 | 0.99× |
| DonQuixote | que | ParallelCPU | 2 threads | 20769 | 4.807 | 1.367 | 28.4 | 3.830 – 5.785 | 1.39× |
| DonQuixote | que | ParallelCPU | 4 threads | 20769 | 3.955 | 0.645 | 16.3 | 3.494 – 4.416 | 1.69× |
| DonQuixote | que | ParallelCPU | 8 threads | 20769 | 4.273 | 0.825 | 19.3 | 3.683 – 4.863 | 1.56× |
| DonQuixote | que | ParallelCPU | 16 threads | 20769 | 4.066 | 0.569 | 14.0 | 3.659 – 4.472 | 1.64× |
| DonQuixote | que | ParallelGPU | local 32 | 20769 | 9.937 | 2.925 | 29.4 | 7.845 – 12.029 | 0.67× |
| DonQuixote | que | ParallelGPU | local 64 | 20769 | 14.410 | 2.171 | 15.1 | 12.857 – 15.963 | 0.46× |
| DonQuixote | que | ParallelGPU | local 128 | 20769 | 10.222 | 3.807 | 37.2 | 7.499 – 12.945 | 0.65× |
| DonQuixote | que | ParallelGPU | local 256 | 20769 | 8.296 | 0.286 | 3.4 | 8.091 – 8.500 | 0.80× |
| Todos×4 | the | SerialCPU | 1 thread | 92076 | 51.854 | 0.776 | 1.5 | 51.299 – 52.409 | 1.00× |
| Todos×4 | the | ParallelCPU | 1 thread | 92076 | 51.098 | 0.779 | 1.5 | 50.541 – 51.655 | 1.01× |
| Todos×4 | the | ParallelCPU | 2 threads | 92076 | 25.276 | 0.226 | 0.9 | 25.114 – 25.438 | 2.05× |
| Todos×4 | the | ParallelCPU | 4 threads | 92076 | 29.313 | 2.519 | 8.6 | 27.511 – 31.115 | 1.77× |
| Todos×4 | the | ParallelCPU | 8 threads | 92076 | 26.406 | 1.266 | 4.8 | 25.500 – 27.312 | 1.96× |
| Todos×4 | the | ParallelCPU | 16 threads | 92076 | 27.084 | 1.249 | 4.6 | 26.190 – 27.977 | 1.91× |
| Todos×4 | the | ParallelGPU | local 32 | 92076 | 64.955 | 9.182 | 14.1 | 58.387 – 71.523 | 0.80× |
| Todos×4 | the | ParallelGPU | local 64 | 92076 | 72.785 | 0.969 | 1.3 | 72.092 – 73.478 | 0.71× |
| Todos×4 | the | ParallelGPU | local 128 | 92076 | 69.204 | 0.914 | 1.3 | 68.550 – 69.858 | 0.75× |
| Todos×4 | the | ParallelGPU | local 256 | 92076 | 69.384 | 1.891 | 2.7 | 68.031 – 70.736 | 0.75× |
| Todos×4 | que | SerialCPU | 1 thread | 83076 | 51.521 | 1.060 | 2.1 | 50.763 – 52.279 | 1.00× |
| Todos×4 | que | ParallelCPU | 1 thread | 83076 | 52.163 | 0.470 | 0.9 | 51.826 – 52.499 | 0.99× |
| Todos×4 | que | ParallelCPU | 2 threads | 83076 | 29.408 | 3.926 | 13.4 | 26.600 – 32.217 | 1.75× |
| Todos×4 | que | ParallelCPU | 4 threads | 83076 | 34.615 | 7.787 | 22.5 | 29.045 – 40.185 | 1.49× |
| Todos×4 | que | ParallelCPU | 8 threads | 83076 | 28.374 | 1.068 | 3.8 | 27.610 – 29.139 | 1.82× |
| Todos×4 | que | ParallelCPU | 16 threads | 83076 | 27.583 | 1.637 | 5.9 | 26.411 – 28.754 | 1.87× |
| Todos×4 | que | ParallelGPU | local 32 | 83076 | 53.589 | 1.480 | 2.8 | 52.530 – 54.648 | 0.96× |
| Todos×4 | que | ParallelGPU | local 64 | 83076 | 68.009 | 1.499 | 2.2 | 66.936 – 69.081 | 0.76× |
| Todos×4 | que | ParallelGPU | local 128 | 83076 | 64.137 | 0.762 | 1.2 | 63.592 – 64.682 | 0.80× |
| Todos×4 | que | ParallelGPU | local 256 | 83076 | 64.324 | 0.745 | 1.2 | 63.791 – 64.857 | 0.80× |
| Todos×16 | the | SerialCPU | 1 thread | 368304 | 213.226 | 13.948 | 6.5 | 203.249 – 223.203 | 1.00× |
| Todos×16 | the | ParallelCPU | 1 thread | 368304 | 207.203 | 2.071 | 1.0 | 205.721 – 208.684 | 1.03× |
| Todos×16 | the | ParallelCPU | 2 threads | 368304 | 104.142 | 1.083 | 1.0 | 103.367 – 104.916 | 2.05× |
| Todos×16 | the | ParallelCPU | 4 threads | 368304 | 107.148 | 4.860 | 4.5 | 103.672 – 110.624 | 1.99× |
| Todos×16 | the | ParallelCPU | 8 threads | 368304 | 107.060 | 4.156 | 3.9 | 104.088 – 110.033 | 1.99× |
| Todos×16 | the | ParallelCPU | 16 threads | 368304 | 108.916 | 3.534 | 3.2 | 106.388 – 111.444 | 1.96× |
| Todos×16 | the | ParallelGPU | local 32 | 368304 | 288.381 | 8.820 | 3.1 | 282.072 – 294.690 | 0.74× |
| Todos×16 | the | ParallelGPU | local 64 | 368304 | 344.244 | 5.460 | 1.6 | 340.338 – 348.150 | 0.62× |
| Todos×16 | the | ParallelGPU | local 128 | 368304 | 331.170 | 11.892 | 3.6 | 322.664 – 339.677 | 0.64× |
| Todos×16 | the | ParallelGPU | local 256 | 368304 | 319.227 | 5.915 | 1.9 | 314.996 – 323.458 | 0.67× |
| Todos×16 | que | SerialCPU | 1 thread | 332304 | 206.147 | 2.797 | 1.4 | 204.146 – 208.148 | 1.00× |
| Todos×16 | que | ParallelCPU | 1 thread | 332304 | 208.788 | 0.736 | 0.4 | 208.262 – 209.315 | 0.99× |
| Todos×16 | que | ParallelCPU | 2 threads | 332304 | 106.512 | 3.361 | 3.2 | 104.108 – 108.916 | 1.94× |
| Todos×16 | que | ParallelCPU | 4 threads | 332304 | 108.620 | 7.169 | 6.6 | 103.492 – 113.748 | 1.90× |
| Todos×16 | que | ParallelCPU | 8 threads | 332304 | 104.552 | 3.352 | 3.2 | 102.154 – 106.950 | 1.97× |
| Todos×16 | que | ParallelCPU | 16 threads | 332304 | 104.872 | 3.353 | 3.2 | 102.474 – 107.271 | 1.97× |
| Todos×16 | que | ParallelGPU | local 32 | 332304 | 251.659 | 8.966 | 3.6 | 245.246 – 258.073 | 0.82× |
| Todos×16 | que | ParallelGPU | local 64 | 332304 | 319.754 | 15.162 | 4.7 | 308.908 – 330.600 | 0.64× |
| Todos×16 | que | ParallelGPU | local 128 | 332304 | 310.546 | 6.711 | 2.2 | 305.746 – 315.347 | 0.66× |
| Todos×16 | que | ParallelGPU | local 256 | 332304 | 319.082 | 19.936 | 6.2 | 304.821 – 333.342 | 0.65× |
