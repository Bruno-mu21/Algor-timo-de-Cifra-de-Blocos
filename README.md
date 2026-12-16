# 🔐 Algoritmo de Cifra de Blocos (Efeito Avalanche & Criptografia Simétrica)

> Implementação em **Java** de um algoritmo de cifra de blocos com foco na análise de propriedades criptográficas fundamentais, como difusão, confusão e o **Efeito Avalanche** (*Avalanche Effect*).

---

## 📌 Visão Geral

Este projeto acadêmico e prático consiste na implementação e experimentação de um **algoritmo de cifra de blocos** simétrico desenvolvido em Java.

O objetivo principal é demonstrar na prática o funcionamento de uma cifra de blocos (processando blocos de 64 bits / 8 bytes) e verificar empiricamente o **efeito avalanche**: uma propriedade criptográfica essencial onde uma pequena alteração no texto em claro (como a modificação de poucos bits) gera uma saída cifrada completamente dispersa e imprevisível.

---

## 🔬 Análise do Efeito Avalanche (Experimento Prático)

O repositório inclui arquivos de teste que comprovam a dispersão gerada pelo algoritmo:

| Arquivo Claro | Conteúdo (Texto Puro) | Diferença Binária | Arquivo Cifrado Resultante | Saída Cifrada (Hexadecimal de 64 bits) |
| :--- | :--- | :--- | :--- | :--- |
| `texto_A.txt` | `AAAA` | Entrada base | `cifrado_C.enc` | `97 E2 01 61 18 A8 57 88` |
| `texto_B.txt` | `AAAB` | Apenas o último byte alterado ('A' $\rightarrow$ 'B') | `cifrado_D.enc` | `EF 94 0C 7B 9A 24 AB DC` |

### 🔍 Conclusão do Experimento:
A alteração de apenas **um caractere** na entrada resultou em um texto cifrado com bytes e bits completamente diferentes em todas as posições do bloco de 64 bits (8 bytes), comprovando a alta taxa de **difusão** e **não linearidade** do algoritmo implementado.

---

## 🛠️ Tecnologias e Ferramentas

- **Linguagem:** [Java](https://www.oracle.com/java/) (JDK 8+)
- **Estrutura de Projeto:** Módulo IntelliJ IDEA (`algoritmo_de_cifra_de_blocos.iml`)
- **Compatibilidade de IDEs:** IntelliJ IDEA, Eclipse, NetBeans e VS Code (com `.gitignore` já configurado)
- **Manipulação de Arquivos:** Fluxos binários (`.enc`) e texto puro (`.txt`)

---

## 📁 Estrutura do Projeto

```text
algoritmo-de-cifra-de-blocos/
│
├── src/                               # Código-fonte Java (classes da cifra e testes)
│   └── ...
├── texto_A.txt                        # Amostra de texto claro A ("AAAA")
├── texto_B.txt                        # Amostra de texto claro B ("AAAB")
├── cifrado_C.enc                      # Bloco cifrado de 64 bits gerado a partir do texto A
├── cifrado_D.enc                      # Bloco cifrado de 64 bits gerado a partir do texto B
├── algoritmo_de_cifra_de_blocos.iml   # Configuração de módulo do IntelliJ IDEA
├── .gitignore                         # Regras de exclusão para compilações e IDEs
└── README.md                          # Documentação do projeto
