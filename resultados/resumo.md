## Tempo médio por método (palavra "the")

| Texto | Caracteres | Ocorrências | SerialCPU (ms) | ParallelCPU 8 threads (ms) | Melhor ParallelCPU (ms) | ParallelGPU (ms) | Speedup CPU | Speedup GPU |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dracula | 881 K | 8104 | 4.23 ± 0.75 | 1.40 ± 0.16 | 1.20 ± 0.18 (16t) | 1.10 ± 0.07 | 3.52× | 3.85× |
| MobyDick | 1.3 M | 14727 | 4.91 ± 0.61 | 1.77 ± 0.10 | 1.63 ± 0.23 (16t) | 1.03 ± 0.03 | 3.02× | 4.76× |
| DonQuixote | 2.2 M | 188 | 7.91 ± 0.45 | 3.05 ± 0.20 | 2.78 ± 0.34 (16t) | 1.53 ± 0.09 | 2.84× | 5.17× |
| Todos×4 | 17.2 M | 92076 | 55.18 ± 1.09 | 17.51 ± 3.86 | 16.38 ± 1.89 (16t) | 7.37 ± 0.35 | 3.37× | 7.49× |
| Todos×16 | 69.0 M | 368304 | 223.68 ± 7.49 | 66.26 ± 6.72 | 58.73 ± 5.79 (16t) | 28.01 ± 0.54 | 3.81× | 7.98× |

## Todas as configurações

| Texto | Palavra | Método | Config. | Ocorrências | Média (ms) | Desvio (ms) | CV (%) | IC 95% (ms) | Speedup |
|---|---|---|---|---:|---:|---:|---:|---|---:|
| Dracula | the | SerialCPU | 1 thread | 8104 | 4.230 | 0.747 | 17.7 | 3.696 – 4.764 | 1.00× |
| Dracula | the | ParallelCPU | 1 thread | 8104 | 4.366 | 0.631 | 14.4 | 3.914 – 4.817 | 0.97× |
| Dracula | the | ParallelCPU | 2 threads | 8104 | 4.614 | 4.585 | 99.4 | 1.335 – 7.894 | 0.92× |
| Dracula | the | ParallelCPU | 4 threads | 8104 | 1.592 | 0.146 | 9.2 | 1.488 – 1.697 | 2.66× |
| Dracula | the | ParallelCPU | 8 threads | 8104 | 1.402 | 0.164 | 11.7 | 1.285 – 1.519 | 3.02× |
| Dracula | the | ParallelCPU | 16 threads | 8104 | 1.203 | 0.178 | 14.8 | 1.075 – 1.330 | 3.52× |
| Dracula | the | ParallelGPU | local 32 | 8104 | 1.388 | 0.220 | 15.8 | 1.231 – 1.545 | 3.05× |
| Dracula | the | ParallelGPU | local 64 | 8104 | 1.196 | 0.109 | 9.1 | 1.119 – 1.274 | 3.54× |
| Dracula | the | ParallelGPU | local 128 | 8104 | 1.099 | 0.073 | 6.6 | 1.047 – 1.151 | 3.85× |
| Dracula | the | ParallelGPU | local 256 | 8104 | 1.102 | 0.201 | 18.2 | 0.959 – 1.246 | 3.84× |
| Dracula | que | SerialCPU | 1 thread | 0 | 3.737 | 0.365 | 9.8 | 3.476 – 3.999 | 1.00× |
| Dracula | que | ParallelCPU | 1 thread | 0 | 4.630 | 0.544 | 11.7 | 4.241 – 5.019 | 0.81× |
| Dracula | que | ParallelCPU | 2 threads | 0 | 2.536 | 0.249 | 9.8 | 2.358 – 2.714 | 1.47× |
| Dracula | que | ParallelCPU | 4 threads | 0 | 1.811 | 0.392 | 21.7 | 1.530 – 2.091 | 2.06× |
| Dracula | que | ParallelCPU | 8 threads | 0 | 1.370 | 0.248 | 18.1 | 1.192 – 1.548 | 2.73× |
| Dracula | que | ParallelCPU | 16 threads | 0 | 1.210 | 0.119 | 9.8 | 1.125 – 1.295 | 3.09× |
| Dracula | que | ParallelGPU | local 32 | 0 | 1.225 | 0.209 | 17.1 | 1.075 – 1.375 | 3.05× |
| Dracula | que | ParallelGPU | local 64 | 0 | 1.078 | 0.137 | 12.7 | 0.980 – 1.176 | 3.47× |
| Dracula | que | ParallelGPU | local 128 | 0 | 1.047 | 0.077 | 7.4 | 0.991 – 1.102 | 3.57× |
| Dracula | que | ParallelGPU | local 256 | 0 | 1.046 | 0.209 | 19.9 | 0.897 – 1.195 | 3.57× |
| MobyDick | the | SerialCPU | 1 thread | 14727 | 4.910 | 0.613 | 12.5 | 4.472 – 5.349 | 1.00× |
| MobyDick | the | ParallelCPU | 1 thread | 14727 | 4.112 | 0.261 | 6.4 | 3.925 – 4.299 | 1.19× |
| MobyDick | the | ParallelCPU | 2 threads | 14727 | 2.618 | 0.395 | 15.1 | 2.335 – 2.901 | 1.88× |
| MobyDick | the | ParallelCPU | 4 threads | 14727 | 1.909 | 0.125 | 6.5 | 1.820 – 1.998 | 2.57× |
| MobyDick | the | ParallelCPU | 8 threads | 14727 | 1.770 | 0.097 | 5.5 | 1.700 – 1.840 | 2.77× |
| MobyDick | the | ParallelCPU | 16 threads | 14727 | 1.627 | 0.226 | 13.9 | 1.466 – 1.789 | 3.02× |
| MobyDick | the | ParallelGPU | local 32 | 14727 | 1.622 | 0.689 | 42.4 | 1.130 – 2.115 | 3.03× |
| MobyDick | the | ParallelGPU | local 64 | 14727 | 1.237 | 0.137 | 11.1 | 1.139 – 1.335 | 3.97× |
| MobyDick | the | ParallelGPU | local 128 | 14727 | 1.171 | 0.076 | 6.5 | 1.117 – 1.225 | 4.19× |
| MobyDick | the | ParallelGPU | local 256 | 14727 | 1.032 | 0.028 | 2.7 | 1.013 – 1.052 | 4.76× |
| MobyDick | que | SerialCPU | 1 thread | 0 | 4.055 | 0.210 | 5.2 | 3.905 – 4.205 | 1.00× |
| MobyDick | que | ParallelCPU | 1 thread | 0 | 4.697 | 0.465 | 9.9 | 4.364 – 5.029 | 0.86× |
| MobyDick | que | ParallelCPU | 2 threads | 0 | 3.110 | 0.268 | 8.6 | 2.918 – 3.301 | 1.30× |
| MobyDick | que | ParallelCPU | 4 threads | 0 | 1.926 | 0.283 | 14.7 | 1.723 – 2.129 | 2.11× |
| MobyDick | que | ParallelCPU | 8 threads | 0 | 1.318 | 0.260 | 19.7 | 1.132 – 1.504 | 3.08× |
| MobyDick | que | ParallelCPU | 16 threads | 0 | 1.419 | 0.197 | 13.9 | 1.278 – 1.560 | 2.86× |
| MobyDick | que | ParallelGPU | local 32 | 0 | 1.317 | 0.126 | 9.5 | 1.227 – 1.406 | 3.08× |
| MobyDick | que | ParallelGPU | local 64 | 0 | 1.146 | 0.066 | 5.7 | 1.099 – 1.193 | 3.54× |
| MobyDick | que | ParallelGPU | local 128 | 0 | 1.062 | 0.100 | 9.4 | 0.991 – 1.133 | 3.82× |
| MobyDick | que | ParallelGPU | local 256 | 0 | 1.224 | 0.133 | 10.8 | 1.129 – 1.319 | 3.31× |
| DonQuixote | the | SerialCPU | 1 thread | 188 | 7.907 | 0.449 | 5.7 | 7.586 – 8.229 | 1.00× |
| DonQuixote | the | ParallelCPU | 1 thread | 188 | 7.081 | 0.348 | 4.9 | 6.832 – 7.330 | 1.12× |
| DonQuixote | the | ParallelCPU | 2 threads | 188 | 4.639 | 0.841 | 18.1 | 4.038 – 5.240 | 1.70× |
| DonQuixote | the | ParallelCPU | 4 threads | 188 | 3.257 | 0.171 | 5.3 | 3.134 – 3.379 | 2.43× |
| DonQuixote | the | ParallelCPU | 8 threads | 188 | 3.054 | 0.204 | 6.7 | 2.908 – 3.200 | 2.59× |
| DonQuixote | the | ParallelCPU | 16 threads | 188 | 2.782 | 0.335 | 12.1 | 2.542 – 3.022 | 2.84× |
| DonQuixote | the | ParallelGPU | local 32 | 188 | 2.273 | 0.120 | 5.3 | 2.187 – 2.359 | 3.48× |
| DonQuixote | the | ParallelGPU | local 64 | 188 | 1.732 | 0.122 | 7.1 | 1.644 – 1.819 | 4.57× |
| DonQuixote | the | ParallelGPU | local 128 | 188 | 1.624 | 0.148 | 9.1 | 1.518 – 1.730 | 4.87× |
| DonQuixote | the | ParallelGPU | local 256 | 188 | 1.530 | 0.086 | 5.6 | 1.468 – 1.591 | 5.17× |
| DonQuixote | que | SerialCPU | 1 thread | 20769 | 8.160 | 0.666 | 8.2 | 7.683 – 8.637 | 1.00× |
| DonQuixote | que | ParallelCPU | 1 thread | 20769 | 7.453 | 0.235 | 3.2 | 7.285 – 7.622 | 1.09× |
| DonQuixote | que | ParallelCPU | 2 threads | 20769 | 3.754 | 0.209 | 5.6 | 3.604 – 3.903 | 2.17× |
| DonQuixote | que | ParallelCPU | 4 threads | 20769 | 2.959 | 0.174 | 5.9 | 2.834 – 3.084 | 2.76× |
| DonQuixote | que | ParallelCPU | 8 threads | 20769 | 2.805 | 0.558 | 19.9 | 2.406 – 3.204 | 2.91× |
| DonQuixote | que | ParallelCPU | 16 threads | 20769 | 2.207 | 0.263 | 11.9 | 2.018 – 2.395 | 3.70× |
| DonQuixote | que | ParallelGPU | local 32 | 20769 | 1.713 | 0.125 | 7.3 | 1.624 – 1.803 | 4.76× |
| DonQuixote | que | ParallelGPU | local 64 | 20769 | 1.537 | 0.111 | 7.2 | 1.458 – 1.616 | 5.31× |
| DonQuixote | que | ParallelGPU | local 128 | 20769 | 1.523 | 0.115 | 7.6 | 1.440 – 1.605 | 5.36× |
| DonQuixote | que | ParallelGPU | local 256 | 20769 | 1.613 | 0.161 | 10.0 | 1.498 – 1.728 | 5.06× |
| Todos×4 | the | SerialCPU | 1 thread | 92076 | 55.179 | 1.089 | 2.0 | 54.400 – 55.958 | 1.00× |
| Todos×4 | the | ParallelCPU | 1 thread | 92076 | 56.493 | 2.094 | 3.7 | 54.995 – 57.991 | 0.98× |
| Todos×4 | the | ParallelCPU | 2 threads | 92076 | 32.057 | 2.781 | 8.7 | 30.068 – 34.046 | 1.72× |
| Todos×4 | the | ParallelCPU | 4 threads | 92076 | 23.099 | 1.166 | 5.0 | 22.265 – 23.933 | 2.39× |
| Todos×4 | the | ParallelCPU | 8 threads | 92076 | 17.509 | 3.864 | 22.1 | 14.745 – 20.273 | 3.15× |
| Todos×4 | the | ParallelCPU | 16 threads | 92076 | 16.383 | 1.892 | 11.6 | 15.030 – 17.737 | 3.37× |
| Todos×4 | the | ParallelGPU | local 32 | 92076 | 12.738 | 0.577 | 4.5 | 12.325 – 13.151 | 4.33× |
| Todos×4 | the | ParallelGPU | local 64 | 92076 | 8.701 | 1.290 | 14.8 | 7.779 – 9.624 | 6.34× |
| Todos×4 | the | ParallelGPU | local 128 | 92076 | 7.365 | 0.351 | 4.8 | 7.114 – 7.616 | 7.49× |
| Todos×4 | the | ParallelGPU | local 256 | 92076 | 7.650 | 0.389 | 5.1 | 7.371 – 7.928 | 7.21× |
| Todos×4 | que | SerialCPU | 1 thread | 83076 | 55.297 | 1.932 | 3.5 | 53.915 – 56.679 | 1.00× |
| Todos×4 | que | ParallelCPU | 1 thread | 83076 | 58.591 | 3.306 | 5.6 | 56.226 – 60.956 | 0.94× |
| Todos×4 | que | ParallelCPU | 2 threads | 83076 | 34.737 | 1.689 | 4.9 | 33.530 – 35.945 | 1.59× |
| Todos×4 | que | ParallelCPU | 4 threads | 83076 | 23.891 | 0.941 | 3.9 | 23.218 – 24.564 | 2.31× |
| Todos×4 | que | ParallelCPU | 8 threads | 83076 | 20.901 | 2.376 | 11.4 | 19.202 – 22.601 | 2.65× |
| Todos×4 | que | ParallelCPU | 16 threads | 83076 | 16.101 | 1.651 | 10.3 | 14.920 – 17.282 | 3.43× |
| Todos×4 | que | ParallelGPU | local 32 | 83076 | 12.104 | 0.638 | 5.3 | 11.648 – 12.560 | 4.57× |
| Todos×4 | que | ParallelGPU | local 64 | 83076 | 9.320 | 1.512 | 16.2 | 8.238 – 10.401 | 5.93× |
| Todos×4 | que | ParallelGPU | local 128 | 83076 | 7.548 | 0.318 | 4.2 | 7.321 – 7.775 | 7.33× |
| Todos×4 | que | ParallelGPU | local 256 | 83076 | 7.960 | 0.726 | 9.1 | 7.440 – 8.479 | 6.95× |
| Todos×16 | the | SerialCPU | 1 thread | 368304 | 223.681 | 7.491 | 3.3 | 218.323 – 229.040 | 1.00× |
| Todos×16 | the | ParallelCPU | 1 thread | 368304 | 223.128 | 2.532 | 1.1 | 221.317 – 224.939 | 1.00× |
| Todos×16 | the | ParallelCPU | 2 threads | 368304 | 123.888 | 5.503 | 4.4 | 119.951 – 127.825 | 1.81× |
| Todos×16 | the | ParallelCPU | 4 threads | 368304 | 85.008 | 5.552 | 6.5 | 81.036 – 88.979 | 2.63× |
| Todos×16 | the | ParallelCPU | 8 threads | 368304 | 66.255 | 6.720 | 10.1 | 61.448 – 71.062 | 3.38× |
| Todos×16 | the | ParallelCPU | 16 threads | 368304 | 58.732 | 5.787 | 9.9 | 54.592 – 62.871 | 3.81× |
| Todos×16 | the | ParallelGPU | local 32 | 368304 | 35.058 | 3.535 | 10.1 | 32.530 – 37.586 | 6.38× |
| Todos×16 | the | ParallelGPU | local 64 | 368304 | 29.778 | 1.201 | 4.0 | 28.918 – 30.637 | 7.51× |
| Todos×16 | the | ParallelGPU | local 128 | 368304 | 28.014 | 0.542 | 1.9 | 27.626 – 28.402 | 7.98× |
| Todos×16 | the | ParallelGPU | local 256 | 368304 | 28.358 | 0.969 | 3.4 | 27.665 – 29.051 | 7.89× |
| Todos×16 | que | SerialCPU | 1 thread | 332304 | 224.277 | 6.057 | 2.7 | 219.945 – 228.610 | 1.00× |
| Todos×16 | que | ParallelCPU | 1 thread | 332304 | 224.393 | 7.474 | 3.3 | 219.046 – 229.739 | 1.00× |
| Todos×16 | que | ParallelCPU | 2 threads | 332304 | 128.511 | 7.405 | 5.8 | 123.213 – 133.808 | 1.75× |
| Todos×16 | que | ParallelCPU | 4 threads | 332304 | 84.867 | 2.837 | 3.3 | 82.838 – 86.897 | 2.64× |
| Todos×16 | que | ParallelCPU | 8 threads | 332304 | 57.592 | 8.376 | 14.5 | 51.600 – 63.583 | 3.89× |
| Todos×16 | que | ParallelCPU | 16 threads | 332304 | 53.679 | 5.353 | 10.0 | 49.850 – 57.508 | 4.18× |
| Todos×16 | que | ParallelGPU | local 32 | 332304 | 37.359 | 5.405 | 14.5 | 33.493 – 41.225 | 6.00× |
| Todos×16 | que | ParallelGPU | local 64 | 332304 | 28.657 | 0.926 | 3.2 | 27.995 – 29.319 | 7.83× |
| Todos×16 | que | ParallelGPU | local 128 | 332304 | 29.181 | 1.281 | 4.4 | 28.265 – 30.098 | 7.69× |
| Todos×16 | que | ParallelGPU | local 256 | 332304 | 29.667 | 4.297 | 14.5 | 26.593 – 32.741 | 7.56× |
