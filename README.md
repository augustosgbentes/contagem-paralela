# Análise comparativa de algoritmos com uso de paralelismo

**Contagem de palavras em texto: Serial (CPU) × Paralelo (CPU, pool de threads) × Paralelo (GPU, OpenCL)**

| | |
|---|---|
| **Disciplina** | Computação Paralela e Concorrente – UNIFOR |
| **Professor** | Izequiel Norões |
| **Dupla** | Augusto Bentes · Pedro Franklin |
| **Repositório** | https://github.com/augustosgbentes/contagem-paralela |
| **Linguagem** | Java 17+ · JOCL 2.0.4 (OpenCL) · Swing |
| **Hardware dos testes** | 8 núcleos lógicos · NVIDIA GeForce GTX 1650 |

---

## Sumário

1. [Resumo](#1-resumo)
2. [Introdução](#2-introdução)
3. [Como executar (bibliotecas e requisitos)](#3-como-executar-bibliotecas-e-requisitos)
4. [Metodologia](#4-metodologia)
5. [Resultados e Discussão](#5-resultados-e-discussão)
6. [Conclusão](#6-conclusão)
7. [Referências](#7-referências)
8. [Anexos – Códigos](#8-anexos--códigos)

---

## 1. Resumo

Este trabalho compara três implementações em Java de um mesmo problema: **contar quantas vezes uma palavra aparece em um texto**. A primeira é **serial** (um laço único na CPU), a segunda é **paralela na CPU** (o texto é dividido entre as threads de um *pool*) e a terceira é **paralela na GPU** (um *kernel* OpenCL, via JOCL, em que cada *work-item* testa uma posição do texto). As três usam exatamente a mesma definição de "palavra" e devolvem **a mesma contagem** em todos os testes.

Um *framework* de testes próprio executou cada configuração **10 vezes** (após 3 execuções de aquecimento), com cinco entradas de 0,9 a 69 milhões de caracteres, duas palavras, de 1 a 16 *threads* na CPU e quatro tamanhos de *work-group* na GPU. Os tempos foram gravados em CSV e resumidos com média, desvio padrão, coeficiente de variação, intervalo de confiança de 95 % e *speedup*. Os gráficos são gerados pelo próprio programa, em Java.

Em uma máquina com CPU de **8 núcleos lógicos** e GPU **NVIDIA GeForce GTX 1650**, o **ParallelCPU** chegou a **3,8× de speedup** e o **ParallelGPU** a **8,0×** no maior texto (224 ms → 59 ms → 28 ms). A vantagem da GPU cresce com o tamanho da entrada: vai de 3,9× no menor texto a 8,0× no maior. Mesmo assim, **cerca de 75 % do tempo da GPU é gasto copiando o texto para a placa**. Só o *kernel*, sozinho, seria ~37× mais rápido que o serial, ou seja, o gargalo deixa de ser o processamento e passa a ser a transferência de dados. Repetindo o *benchmark* num segundo ambiente (máquina virtual Linux com 2 núcleos e sem GPU), a CPU paralela parou em 2,05× e o mesmo *kernel* OpenCL, rodando na CPU, ficou mais lento que o serial (0,74×). Isso mostra que o ganho de cada abordagem depende diretamente do hardware disponível.

---

## 2. Introdução

A busca por padrões em texto aparece em indexação, mineração de texto, análise de *logs* e bioinformática. Contar uma palavra é um problema **trivialmente paralelizável** (*embarrassingly parallel*): cada trecho do texto pode ser analisado de forma independente e só no final os resultados são somados. Isso faz dele um bom caso para comparar o custo e o benefício de três formas de executar o mesmo algoritmo.

### 2.1 Métodos escolhidos

| Método | Ideia | Onde está |
|---|---|---|
| **SerialCPU** | Um laço percorre o texto **palavra por palavra** e compara cada uma com a palavra buscada. | [`SerialCPU.java`](src/br/unifor/cpc/SerialCPU.java) |
| **ParallelCPU** | O texto é dividido em **N partes** (sem cortar palavras ao meio). Cada parte vira uma tarefa de um `ExecutorService` com **N threads**, e as contagens parciais são somadas (redução). | [`ParallelCPU.java`](src/br/unifor/cpc/ParallelCPU.java) |
| **ParallelGPU** | O texto (UTF-16) é copiado para a GPU. Cada **work-item** verifica se a palavra começa na sua posição. Cada **work-group** soma seus acertos em memória local (redução em árvore) e a CPU soma os parciais dos grupos. | [`ParallelGPU.java`](src/br/unifor/cpc/ParallelGPU.java) |

### 2.2 Definição de "palavra" (igual nos três métodos)

Para comparar desempenho, os três métodos precisam calcular **a mesma coisa**. Por isso:

* o texto é convertido para minúsculas uma única vez, na leitura, então a busca **não diferencia maiúsculas de minúsculas**;
* uma palavra é uma sequência de **letras e dígitos**, incluindo letras acentuadas (`á`, `ñ`, `ç`...);
* qualquer outro caractere (espaço, pontuação, apóstrofo, hífen, aspas) é separador. Assim, `the` **não** é contado dentro de `there`, e `Dracula's` conta como `dracula`.

A regra está em `TextUtils.isWordChar` (Java) e na função `is_word_char` do *kernel* (C/OpenCL), com o mesmo código. Os resultados foram conferidos com `grep` (ex.: 8 104 ocorrências de "the" em *Dracula*, 14 727 em *Moby Dick*, 1 065 de "señor" em *Don Quijote*).

### 2.3 Abordagem

1. Implementar os três métodos e um programa (`Main`) que imprime o resultado no formato pedido: `SerialCPU: 8104 ocorrências em 4,23 ms`.
2. Construir um *framework* de testes (`Benchmark`) que varia o **tamanho e a natureza da entrada** e a **configuração de paralelismo**, repete cada medição e grava tudo em **CSV**.
3. Calcular estatísticas e **gerar os gráficos em Java** (`ChartGenerator`), com um visualizador **Swing** (`App`) como extra.

---

## 3. Como executar (bibliotecas e requisitos)

### 3.1 Requisitos

| Item | Observação |
|---|---|
| **JDK 17 ou superior** | Confira com `javac -version`. O código usa *text blocks* e *records*. |
| **JOCL 2.0.4** | Já vem no projeto em **`lib/jocl-2.0.4.jar`**. Não é preciso baixar nada. O `.jar` já contém as bibliotecas nativas para Windows, Linux e macOS (x86-64 e Apple Silicon). |
| **Driver OpenCL** | Vem junto com o driver de vídeo (NVIDIA, AMD ou Intel). Sem ele, só o `ParallelGPU` deixa de rodar, e o programa avisa e continua com a CPU. |

### 3.2 Estrutura do projeto

```
contagem-paralela/
├── lib/jocl-2.0.4.jar          <- BIBLIOTECA (já incluída; deixe nesta pasta)
├── amostras/                   <- textos de entrada (.txt)
├── src/br/unifor/cpc/          <- código-fonte
│   ├── SerialCPU.java          <- método 1
│   ├── ParallelCPU.java        <- método 2
│   ├── ParallelGPU.java        <- método 3 (kernel OpenCL incluído)
│   ├── TextUtils.java          <- leitura do texto e regra de "palavra"
│   ├── Main.java               <- execução simples (formato do enunciado)
│   ├── Benchmark.java          <- framework de testes -> CSV
│   ├── Stats.java              <- estatística (média, desvio, IC 95%)
│   ├── ChartGenerator.java     <- gráficos PNG (Java2D)
│   └── App.java                <- interface Swing (extra)
├── resultados/                 <- CSV, tabelas .md e gráficos .png gerados
├── resultados-ambiente2/       <- mesmas medições no Ambiente 2 (VM Linux, sem GPU)
├── run.bat / run.sh            <- compilam e executam (Windows / Linux-macOS)
└── pom.xml                     <- alternativa para Maven/IDE
```

### 3.3 Pelo terminal (recomendado)

Os scripts **compilam e executam**. Eles já colocam `lib/jocl-2.0.4.jar` no *classpath*, então funcionam sem configuração. Rode-os **na pasta do projeto**:

```bat
:: Windows
run.bat contar amostras\Dracula-165307.txt the        (os 3 métodos, uma vez)
run.bat contar amostras\Dracula-165307.txt the 8      (com 8 threads)
run.bat benchmark                                     (todas as medições -> resultados\)
run.bat graficos                                      (refaz só os gráficos a partir do CSV)
run.bat app                                           (interface Swing)
```

```bash
# Linux / macOS
./run.sh contar amostras/Dracula-165307.txt the
./run.sh benchmark
./run.sh app
```

Para compilar e rodar "na mão", o importante é **pôr o `.jar` no classpath** (no Windows o separador é `;`, no Linux/macOS é `:`):

```bat
javac -encoding UTF-8 -cp lib\jocl-2.0.4.jar -d out src\br\unifor\cpc\*.java
java -Xmx2g -cp out;lib\jocl-2.0.4.jar br.unifor.cpc.Main amostras\Dracula-165307.txt the
```

Opções do benchmark: `--runs 10 --warmup 3 --threads 1,2,4,8,16 --local 32,64,128,256 --words the,que --scales 4,16 --no-gpu`.

### 3.4 Em uma IDE

* **IntelliJ IDEA**: *File → Project Structure → Modules → Dependencies → + → JARs* e selecione `lib/jocl-2.0.4.jar`. Marque `src` como *Sources Root*.
* **Eclipse**: botão direito no projeto → *Build Path → Configure Build Path → Libraries → Add JARs…* → `lib/jocl-2.0.4.jar`.
* **NetBeans**: *Project Properties → Libraries → Add JAR/Folder* → `lib/jocl-2.0.4.jar`.
* **Maven**: o `pom.xml` usa a mesma JOCL 2.0.4 do Maven Central (`org.jocl:jocl:2.0.4`), então dá para importar o projeto como Maven.

Execute com o diretório de trabalho na **raiz do projeto**, porque os caminhos `amostras/` e `resultados/` são relativos. Para o maior texto, use `-Xmx2g`.

### 3.5 Problemas comuns

| Sintoma | Solução |
|---|---|
| `ParallelGPU: não executado – Could not initialize native OpenCL library` | Falta o driver OpenCL. Instale ou atualize o driver da placa de vídeo. |
| O programa escolheu a GPU errada (ex.: integrada em vez da dedicada) | Liste os dispositivos rodando o `Main` com o argumento `--dispositivos` e force um deles com a VM option `-Dgpu.device=N`. |
| Acentos aparecem como `?` no console do Windows | O `run.bat` já executa `chcp 65001`. Se rodar na mão, execute `chcp 65001` antes. |
| `OutOfMemoryError` no benchmark | Use `-Xmx2g` (já está nos scripts) ou `--scales 4` para não criar o texto de 69 M. |

---

## 4. Metodologia

### 4.1 Implementação dos algoritmos

**SerialCPU.** Um laço `while` pula separadores, lê a próxima palavra inteira e compara o comprimento e os caracteres com a palavra buscada. A complexidade é O(n) e cada caractere é lido uma vez.

**ParallelCPU.**
1. `splitPoints` divide o texto em N partes de tamanho parecido. Se um corte cair no meio de uma palavra, ele é empurrado até o fim dela, então **nenhuma palavra é contada duas vezes nem cortada**.
2. Cada parte é enviada (`submit`) a um `Executors.newFixedThreadPool(N)` e executa o **mesmo laço do serial**, restrito ao seu intervalo.
3. As N contagens (`Future<Integer>`) são somadas: é a **redução**.

O *pool* é criado uma única vez e reaproveitado, então o tempo medido não inclui criar threads.

**ParallelGPU.**
1. **Setup (uma vez):** escolhe o dispositivo (prefere a GPU **dedicada**, a que não compartilha a RAM do sistema; senão a integrada; sem GPU, qualquer dispositivo OpenCL), cria o contexto e a fila e compila o *kernel*. Esse tempo é medido à parte (≈ 0,4–1,2 s).
2. **Por contagem:** copia o texto (`ushort`, 2 bytes por caractere) e a palavra para a memória da GPU, executa o *kernel* com *global size* = n arredondado para múltiplo do *local size* e lê de volta um inteiro por *work-group*.
3. **Kernel:** cada *work-item* `i` vale 1 se `text[i..i+len)` é igual à palavra, o caractere anterior **não** é de palavra e o seguinte também **não** é. Os valores são somados em `__local` por redução em árvore (`barrier` + passos `s/2`). Assim, em vez de n inteiros, só n / *local size* parciais voltam para a CPU.

O tempo de cada contagem na GPU é dividido em três etapas: **cópia CPU→GPU**, **execução do kernel** (até o `clFinish`) e **cópia GPU→CPU + soma final**.

### 4.2 Framework de teste

`Benchmark.java` executa, para cada **texto × palavra**:

| Método | Configurações testadas |
|---|---|
| SerialCPU | 1 thread |
| ParallelCPU | 1, 2, 4, 8, 16 threads (+ o nº de núcleos da máquina, se for diferente) |
| ParallelGPU | *work-group* (local size) de 32, 64, 128 e 256 |

* **3 execuções de aquecimento** são descartadas antes de cada configuração. Elas servem para o compilador JIT da JVM otimizar o código e para o driver OpenCL fazer suas inicializações tardias.
* **10 amostras medidas** por configuração (o enunciado pede no mínimo 3), cronometradas com `System.nanoTime()`.
* A leitura do arquivo **não** entra no tempo: o texto é carregado uma vez e o mesmo `char[]` é usado pelos três métodos.
* Toda amostra vai para `resultados/resultados_brutos.csv`. No final o programa gera `resumo.csv`, `resumo.md` (tabelas), `ambiente.txt` e os gráficos.
* O CSV bruto tem uma coluna `maquina`, então dá para juntar medições de máquinas diferentes. O *benchmark* foi executado em **dois ambientes** (seção 4.5): `resultados/` e `resultados-ambiente2/`.

### 4.3 Conjuntos de dados

| Texto | Origem | Idioma | Caracteres | Por que foi usado |
|---|---|---|---:|---|
| Dracula | Projeto Gutenberg (amostra) | inglês | 0,88 M | menor entrada |
| MobyDick | Projeto Gutenberg (amostra) | inglês | 1,28 M | tamanho intermediário |
| DonQuixote | Projeto Gutenberg (amostra) | **espanhol** | 2,17 M | outro idioma, mais acentos |
| Todos×4 | os três concatenados, repetidos 4× | misto | 17,2 M | entrada grande (sintética) |
| Todos×16 | os três concatenados, repetidos 16× | misto | 69,0 M | entrada muito grande (sintética) |

Duas palavras foram buscadas: **"the"** (muito frequente nos textos em inglês e quase ausente no espanhol, só 188 vezes, no cabeçalho do Gutenberg) e **"que"** (o inverso). Isso varia a *natureza* da entrada: mesmo tamanho, frequências de acerto muito diferentes.

### 4.4 Análise estatística

Para cada configuração, com as n = 10 amostras:

* **Média** e **desvio padrão amostral** *s*;
* **Coeficiente de variação** CV = *s* / média, que mede a estabilidade da medição;
* **Intervalo de confiança de 95 %** da média: média ± t₀,₉₇₅;₉ · *s*/√n, com t = 2,262 (distribuição t de Student);
* **Speedup** = média(SerialCPU) / média(configuração);
* **Eficiência** (CPU) = speedup / nº de threads.

### 4.5 Ambientes de execução

Para observar como o desempenho varia com o hardware, o mesmo *benchmark* (mesmo código, mesmos textos, mesmas configurações e 10 amostras) foi executado em **dois ambientes bem diferentes**:

| | **Ambiente 1 – PC (principal)** | **Ambiente 2 – Máquina virtual Linux** |
|---|---|---|
| Arquivo | [`resultados/ambiente.txt`](resultados/ambiente.txt) | [`resultados-ambiente2/ambiente.txt`](resultados-ambiente2/ambiente.txt) |
| CPU | **8 núcleos lógicos** | Intel Xeon 2,3 GHz, **2 núcleos lógicos** |
| Dispositivo OpenCL | **NVIDIA GeForce GTX 1650** (GPU dedicada; o PC também tem uma Intel UHD Graphics 630 integrada, e o programa escolhe a dedicada) | **Sem GPU**: o OpenCL roda na própria CPU (driver PoCL) |
| SO / Java | Windows 11 / OpenJDK 21.0.2 | Linux / OpenJDK 21.0.13 |
| JVM | `-Xmx2g` | `-Xmx2g` |
| Setup OpenCL (uma vez) | 429 ms | 312 ms |

A análise principal (seções 5.1 a 5.8) usa o **Ambiente 1**. A seção 5.10 compara os dois.

---

## 5. Resultados e Discussão

Tabela completa (todas as configurações, com desvio, CV e IC 95 %): [`resultados/resumo.md`](resultados/resumo.md). Dados brutos (1 000 amostras): [`resultados/resultados_brutos.csv`](resultados/resultados_brutos.csv).

### 5.1 Visão geral (palavra "the")

| Texto | Caracteres | Ocorrências | SerialCPU (ms) | ParallelCPU 8 threads (ms) | Melhor ParallelCPU (ms) | Melhor ParallelGPU (ms) | Speedup CPU | Speedup GPU |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dracula | 0,88 M | 8 104 | 4,23 ± 0,75 | 1,40 ± 0,16 | 1,20 ± 0,18 (16 t) | 1,10 ± 0,07 | 3,52× | 3,85× |
| MobyDick | 1,26 M | 14 727 | 4,91 ± 0,61 | 1,77 ± 0,10 | 1,63 ± 0,23 (16 t) | 1,03 ± 0,03 | 3,02× | 4,76× |
| DonQuixote | 2,17 M | 188 | 7,91 ± 0,45 | 3,05 ± 0,20 | 2,78 ± 0,34 (16 t) | 1,53 ± 0,09 | 2,84× | 5,17× |
| Todos×4 | 17,2 M | 92 076 | 55,18 ± 1,09 | 17,51 ± 3,86 | 16,38 ± 1,89 (16 t) | 7,37 ± 0,35 | 3,37× | 7,49× |
| Todos×16 | 69,0 M | 368 304 | 223,68 ± 7,49 | 66,26 ± 6,72 | 58,73 ± 5,79 (16 t) | 28,01 ± 0,54 | 3,81× | 7,98× |

*(valores: média ± desvio padrão de 10 amostras; "melhor" = configuração de menor tempo médio)*

**Corretude.** Em **todas** as 100 combinações (5 textos × 2 palavras × 10 configurações), os três métodos deram a mesma contagem (coluna `contagem_confere = sim` em `resumo.csv`). Há também uma checagem cruzada: Todos×4 tem 92 076 = 4 × (8 104 + 14 727 + 188) ocorrências de "the".

### 5.2 Tempo × tamanho da entrada

![Tempo vs tamanho](resultados/01_tempo_vs_tamanho.png)

* Nas escalas log-log, a reta do **SerialCPU** tem inclinação ≈ 1: o tempo cresce **linearmente** com o tamanho do texto (O(n)). Multiplicar a entrada por 4 (Todos×4 → Todos×16) multiplica o tempo por 4,05.
* O **ParallelGPU** fica praticamente **parado em ~1 ms** nos três textos pequenos (1,10 → 1,03 → 1,53 ms). Nesse tamanho o tempo é dominado por **custos fixos**: chamadas ao driver, criação de *buffers* e latência do barramento. Só nos textos grandes o tempo da GPU passa a crescer com n.
* Por isso as curvas da CPU paralela e da GPU quase se encostam no menor texto (1,20 ms contra 1,10 ms) e se afastam conforme a entrada cresce.

### 5.3 Speedup por texto

![Speedup](resultados/02_speedup_por_texto.png)

* O **ParallelCPU** fica entre **2,8× e 3,8×** em todos os textos, um ganho estável que não depende muito do tamanho.
* O **ParallelGPU** tem um ganho que **cresce com a entrada**: 3,9× (0,9 M) → 4,8× → 5,2× → 7,5× → **8,0×** (69 M). Quanto mais dados, mais o custo fixo de usar a GPU é amortizado.
* No maior texto a GPU é **2,1× mais rápida que a melhor versão em CPU** (28,0 ms contra 58,7 ms). Os intervalos de confiança não se sobrepõem: 27,6–28,4 ms contra 54,6–62,9 ms.

### 5.4 Efeito do número de threads (núcleos)

![Speedup vs threads](resultados/03_speedup_vs_threads.png)

| Threads | 1 | 2 | 4 | 8 | 16 |
|---|---:|---:|---:|---:|---:|
| Speedup (Todos×16, "the") | 1,00× | 1,81× | 2,63× | 3,38× | 3,81× |
| Eficiência (speedup / threads) | 1,00 | 0,90 | 0,66 | 0,42 | 0,24 |

* **De 1 para 2 threads** o ganho é quase ideal (eficiência 0,90).
* **De 2 para 4 e de 4 para 8** o *speedup* continua subindo, mas cada vez menos. A eficiência cai, primeiro, porque 8 núcleos *lógicos* não equivalem necessariamente a 8 núcleos completos: com *Hyper-Threading*, dois núcleos lógicos dividem o mesmo núcleo físico (vale conferir no Gerenciador de Tarefas quantos núcleos físicos a CPU tem). Além disso, todas as threads disputam a **mesma memória RAM**, e o problema lê muitos dados e faz pouca conta. O *turbo* da CPU também diminui a frequência quando muitos núcleos trabalham juntos.
* **16 threads** (mais que os 8 núcleos lógicos) ainda deu um pequeno ganho (3,4× → 3,8×). Com mais partes, menores, a carga se equilibra melhor: se um núcleo está ocupado com outro processo do Windows, as outras threads terminam o trabalho restante.
* Com **1 thread** no *pool*, o ParallelCPU ficou ~igual ao serial (0,97–1,19× com "the"). A sobrecarga do `ExecutorService` é desprezível e o ganho vem mesmo do paralelismo.
* Tudo isso é coerente com a **Lei de Amdahl**: a parte serial do algoritmo (calcular cortes e somar os parciais) é mínima, então o limite vem do **hardware** (núcleos físicos e banda de memória), não do código.

### 5.5 ParallelGPU: para onde vai o tempo

![Etapas GPU](resultados/04_gpu_etapas.png)

| Todos×16 (69 M caracteres, 138 MB em UTF-16) | Tempo médio |
|---|---:|
| Cópia CPU → GPU | 21,1 ms (75 %) |
| Execução do *kernel* | 6,0 ms (21 %) |
| Cópia GPU → CPU + soma dos parciais | 0,9 ms (3 %) |
| **Total** | **28,0 ms** |

* Esse é o resultado mais importante do trabalho: **cerca de 75 % do tempo da GPU é cópia de dados pelo barramento PCIe** (≈ 6,5 GB/s efetivos). A execução do *kernel* responde por apenas ~20 %.
* **Só o *kernel*** processa os 69 M caracteres em **6 ms**, ~**37× mais rápido que o serial** (224 ms). A GPU faz a contagem muito rápido, mas o texto precisa chegar até ela primeiro.
* O problema tem **baixa intensidade aritmética**: cada caractere é lido e comparado uma vez, sem conta pesada. Quanto menos processamento por byte, mais a transferência pesa. Em problemas com muita conta por dado (multiplicação de matrizes, simulações), a GPU ganharia por uma margem muito maior.
* O **setup** do OpenCL (429 ms no benchmark, ≈ 1,2 s numa execução isolada) não entra nesses tempos, porque é feito uma vez. Numa execução única, como o exemplo do enunciado (`ParallelGPU: … em 2705 ms`), é esse custo que domina, e a GPU parece lenta sem ser.
* **Otimizações naturais:** manter o texto na GPU e fazer várias buscas por cópia (o custo de 21 ms seria pago uma vez só), usar memória *pinned* para acelerar a transferência, ou enviar o texto em 1 byte por caractere em vez de 2, o que reduziria a cópia pela metade.

### 5.6 Tamanho do work-group

![Work-group](resultados/05_gpu_work_group.png)

* *Work-groups* de **128 e 256** foram os melhores em todos os textos. **32** foi o pior: até 1,7× mais lento no Todos×4.
* Na arquitetura NVIDIA, as threads são executadas em grupos de 32 (*warps*). Com *work-groups* pequenos, cada multiprocessador fica com poucas *warps* para alternar enquanto espera a memória, ou seja, a **latência de memória fica exposta**. Grupos maiores dão ao escalonador mais trabalho para esconder essa espera, e a redução também gera menos parciais para copiar de volta: em Todos×16, a cópia de volta cai de 3,0 ms (32) para 0,45 ms (256).
* É por isso que o *benchmark* testa vários tamanhos em vez de fixar um: o melhor valor depende da arquitetura da placa.

### 5.7 Estabilidade das medições

![Amostras](resultados/06_amostras_maior_texto.png)

* No maior texto, a GPU teve o tempo **mais estável** (CV 1,9 %, IC 27,6–28,4 ms). O serial teve CV 3,3 % e a CPU paralela, CV ~10 %. Com muitas threads, a CPU paralela disputa os núcleos com outros processos do Windows, enquanto a GPU fica dedicada.
* Os intervalos de confiança de 95 % dos três métodos **não se sobrepõem**, então as diferenças são **estatisticamente significativas**.
* Nos textos pequenos o CV é maior (10–20 %), e há casos extremos: em Dracula com 2 threads, a primeira amostra levou 17,5 ms contra ~3 ms das outras (CV 99 %). Isso mostra por que **medições de poucos milissegundos precisam de aquecimento e de várias repetições**.

### 5.8 Natureza dos dados (palavra buscada)

* **"the"** aparece 368 304 vezes no Todos×16 e **"que"** 332 304 vezes. Nos textos em inglês, "que" aparece **0 vezes** (Dracula, Moby Dick), e no *Don Quijote* "the" aparece só 188 vezes.
* Mesmo assim, os tempos são **praticamente iguais** para as duas palavras: no Todos×16, o serial levou 223,7 ms ("the") e 224,3 ms ("que"), e a GPU 28,0 ms e 28,7 ms. O custo é dominado por **percorrer o texto inteiro**, não pela quantidade de acertos, o que é coerente com O(n) independente da palavra.

### 5.9 Interface Swing (extra)

O `App` permite rodar a contagem escolhendo arquivo, palavra e número de threads, e visualizar os gráficos a partir de qualquer `resumo.csv`:

| Aba "Contagem" (execução no Ambiente 2, sem GPU) | Aba "Gráficos" (resultados do Ambiente 1) |
|---|---|
| ![App contagem](docs/app_contagem.png) | ![App gráficos](docs/app_graficos.png) |

### 5.10 Execução em ambientes variados

O mesmo *benchmark* foi executado no **Ambiente 2** (máquina virtual Linux, 2 núcleos, sem GPU; o OpenCL roda na CPU). Resultados completos e gráficos: [`resultados-ambiente2/`](resultados-ambiente2/resumo.md).

**Maior texto (Todos×16, 69 M caracteres, palavra "the"), média de 10 amostras:**

| | Ambiente 1 – PC (8 núcleos + GTX 1650) | Ambiente 2 – VM (2 núcleos, sem GPU) |
|---|---:|---:|
| SerialCPU | 223,7 ms | 213,2 ms |
| Melhor ParallelCPU | 58,7 ms (16 threads) → **3,81×** | 104,1 ms (2 threads) → **2,05×** |
| Melhor ParallelGPU (OpenCL) | 28,0 ms (local 128) → **7,98×** | 288,4 ms (local 32) → **0,74×** |
| OpenCL: cópia CPU → dispositivo | 21,1 ms (75 %) | 66,8 ms (23 %) |
| OpenCL: execução do *kernel* | 6,0 ms (21 %) | 217,5 ms (75 %) |
| Contagem dos três métodos | iguais em 100/100 combinações | iguais em 100/100 combinações |

**Speedup do ParallelCPU por número de threads (Todos×16):**

| Threads | 1 | 2 | 4 | 8 | 16 |
|---|---:|---:|---:|---:|---:|
| Ambiente 1 (8 núcleos) | 1,00× | 1,81× | 2,63× | 3,38× | 3,81× |
| Ambiente 2 (2 núcleos) | 1,03× | **2,05×** | 1,99× | 1,99× | 1,96× |

**O que a comparação mostra:**

* **O serial é praticamente igual nos dois ambientes** (224 × 213 ms). Um núcleo sozinho tem desempenho parecido nas duas máquinas, então as diferenças abaixo vêm do **paralelismo disponível**, não da velocidade de cada núcleo.
* **A CPU paralela escala até o número de núcleos e para ali.** No Ambiente 2 o ganho é ~2× com 2 threads (eficiência ≈ 1,0) e **não melhora nada** com 4, 8 ou 16. No Ambiente 1 continua subindo até 16 threads. É a demonstração prática de que o limite do paralelismo em CPU é o **hardware**.
* **O mesmo *kernel* OpenCL tem desempenho oposto conforme o dispositivo.** Na GTX 1650 a execução do *kernel* leva **6 ms**. Na CPU de 2 núcleos, o mesmo código leva **217 ms**, ~36× mais lento, e fica até mais lento que o serial (0,74×), porque o modelo de "um *work-item* por caractere" só compensa com milhares de núcleos de GPU.
* **O gargalo muda de lugar.** Na GPU real, 75 % do tempo é **cópia de dados** e o cálculo é barato. Sem GPU, 75 % do tempo é **cálculo** e a cópia pesa pouco.
* **O melhor *work-group* também muda:** 128–256 na NVIDIA e 32 na CPU. O tamanho ideal depende da arquitetura, por isso o *benchmark* testa vários.
* Nos dois ambientes os três métodos deram **exatamente as mesmas contagens**, o que confirma que a implementação é portável e correta em Windows e Linux, com GPU e sem GPU.

---

## 6. Conclusão

* As três versões foram implementadas com **resultado idêntico** em todos os 100 cenários, o que garante uma comparação de desempenho justa.
* O **paralelismo na CPU** com *pool* de threads deu um ganho real de **≈ 3–4×** com 8 núcleos lógicos, abaixo do ideal (8×). O limite vem do hardware (núcleos físicos e banda de memória), não do algoritmo, cuja parte serial é desprezível (Lei de Amdahl).
* A **GPU (GTX 1650)** foi a mais rápida em todos os tamanhos, com vantagem que cresce com a entrada: de **3,9×** a **8,0×** sobre o serial e **2,1×** sobre a melhor versão em CPU no maior texto. Para textos pequenos, os custos fixos deixam GPU e CPU paralela praticamente empatadas.
* O gargalo da GPU **não é o cálculo, e sim a transferência**: ~75 % do tempo é cópia do texto pelo PCIe, e o *kernel* sozinho seria ~37× mais rápido que o serial. Para um problema de baixa intensidade aritmética como este, a GPU compensa de verdade quando o volume é grande ou quando os dados são reaproveitados em várias operações.
* A comparação entre os **dois ambientes** confirma que o resultado depende do hardware: com 2 núcleos e sem GPU, a CPU paralela para em ~2× e o mesmo *kernel* OpenCL fica 36× mais lento que na GTX 1650. Usar a GPU só compensa quando há uma GPU de verdade.
* Em resumo: **para poucos dados, qualquer versão paralela resolve em ~1 ms e a simplicidade do código pesa mais; para volumes grandes, a GPU é a melhor escolha, desde que se leve em conta o custo de setup (~0,4–1,2 s) e de transferência; a CPU paralela é o meio-termo mais simples e previsível.**

**Trabalhos futuros:** manter o texto na GPU e buscar várias palavras por cópia; transferir o texto em 1 byte por caractere; usar memória *pinned*; comparar com `parallelStream()` e com o *framework* Fork/Join; repetir as medições em mais máquinas (por exemplo, a do Pedro) e com outras GPUs.

---

## 7. Referências

1. AMDAHL, G. M. Validity of the single processor approach to achieving large scale computing capabilities. *AFIPS Conference Proceedings*, v. 30, p. 483–485, 1967.
2. PACHECO, P.; MALENSEK, M. *An Introduction to Parallel Programming*. 2. ed. Morgan Kaufmann, 2021.
3. GOETZ, B. et al. *Java Concurrency in Practice*. Addison-Wesley, 2006.
4. KHRONOS GROUP. *The OpenCL Specification*. Disponível em: https://www.khronos.org/opencl/
5. JOCL – Java bindings for OpenCL. Disponível em: http://www.jocl.org/
6. ORACLE. *Java SE 17 API – java.util.concurrent.ExecutorService*. Disponível em: https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ExecutorService.html
7. PROJECT GUTENBERG. *Dracula*, *Moby Dick* e *Don Quijote*. Disponível em: https://www.gutenberg.org/
8. NVIDIA. *OpenCL Best Practices Guide*. NVIDIA Corporation.
9. PoCL – Portable Computing Language (OpenCL para CPU). Disponível em: https://portablecl.org/

---

## 8. Anexos – Códigos

Código completo: **https://github.com/augustosgbentes/contagem-paralela** (pasta [`src/br/unifor/cpc`](src/br/unifor/cpc)).

### 8.1 SerialCPU – laço principal

```java
public static int countRange(char[] text, int from, int to, char[] word) {
    int count = 0, i = from;
    while (i < to) {
        while (i < to && !isWordChar(text[i])) i++;
        if (i >= to) break;
        int start = i;
        while (i < text.length && isWordChar(text[i])) i++;
        if (i - start == word.length && sameChars(text, start, word)) count++;
    }
    return count;
}
```

### 8.2 ParallelCPU – divisão, pool de threads e redução

```java
public int count(char[] text, char[] word) throws InterruptedException {
    int[] bounds = splitPoints(text, threads);
    List<Future<Integer>> parts = new ArrayList<>(threads);
    for (int t = 0; t < threads; t++) {
        final int from = bounds[t], to = bounds[t + 1];
        parts.add(pool.submit(() -> SerialCPU.countRange(text, from, to, word)));
    }
    int total = 0;
    for (Future<Integer> f : parts) total += f.get();
    return total;
}
```

### 8.3 ParallelGPU – kernel OpenCL

```c
__kernel void count_word(__global const ushort* text, const int n,
                         __global const ushort* word, const int wlen,
                         __global int* partial, __local int* scratch)
{
    const int i = get_global_id(0), lid = get_local_id(0);
    int hit = 0;
    if (i < n && i + wlen <= n && text[i] == word[0]
            && (i == 0 || !is_word_char(text[i - 1]))) {
        hit = 1;
        for (int k = 1; k < wlen; k++) if (text[i + k] != word[k]) { hit = 0; break; }
        if (hit && i + wlen < n && is_word_char(text[i + wlen])) hit = 0;
    }
    scratch[lid] = hit;
    barrier(CLK_LOCAL_MEM_FENCE);
    for (int s = get_local_size(0) / 2; s > 0; s >>= 1) {
        if (lid < s) scratch[lid] += scratch[lid + s];
        barrier(CLK_LOCAL_MEM_FENCE);
    }
    if (lid == 0) partial[get_group_id(0)] = scratch[0];
}
```

### 8.4 ParallelGPU – chamada pelo Java (JOCL)

```java
clEnqueueWriteBuffer(queue, textMem, CL_TRUE, 0, Sizeof.cl_short * n, Pointer.to(text), 0, null, null);
clSetKernelArg(kernel, 5, Sizeof.cl_int * local, null);
clEnqueueNDRangeKernel(queue, kernel, 1, null, new long[]{global}, new long[]{local}, 0, null, null);
clFinish(queue);
clEnqueueReadBuffer(queue, partialMem, CL_TRUE, 0, Sizeof.cl_int * groups, Pointer.to(partial), 0, null, null);
int total = 0; for (int p : partial) total += p;
```
