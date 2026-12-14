# terreno-lp2

Projeto da disciplina Linguagem de Programação II (IMD/UFRN) para geração procedural de mapas de terrenos aleatórios em Java.

O programa gera um mapa de altitudes usando os algoritmos Diamond-Square ou Value Noise e converte em uma imagem colorida, com sombreamento opcional. Tudo é feito por uma interface gráfica (Swing).

## Estrutura do projeto

```
terreno-lp2/
├── lib/
│   └── forms_rt.jar
├── resources/
│   ├── cores_30.hex
│   ├── cores_30alt.hex
│   ├── cores_60.hex
│   └── escala_cinza.hex
├── src/
│   ├── GUI/
│   │   ├── Interface.java
│   │   ├── PainelImagem.java
│   │   └── PainelPaleta.java
│   ├── controlador/
│   │   └── Controlador.java
│   ├── enums/
│   │   ├── AlgoritmoEnum.java
│   │   ├── PaletaEnum.java
│   │   ├── SaidaEnum.java
│   │   └── TamanhosEnum.java
│   ├── gerador/
│   │   ├── GeradorAltitude.java
│   │   ├── GeradorFactory.java
│   │   ├── DiamondSquare.java
│   │   └── ValueNoise.java
│   ├── renderizador/
│   │   ├── Paleta.java
│   │   └── Renderizador.java
│   ├── saida/
│   │   ├── ISaida.java
│   │   ├── DadosSaida.java
│   │   ├── SaidaFactory.java
│   │   ├── SaidaImagem.java
│   │   └── SaidaTexto.java
│   └── terreno/
│       ├── Terreno.java
│       └── PosicaoInvalidaException.java
└── test/
    ├── gerador/
    ├── saida/
    └── terreno/
```

## Como compilar

Na raiz do projeto:

```bash
mkdir -p out
javac -cp "lib/forms_rt.jar" -d out $(find src -name "*.java")
```

## Como executar

Também na raiz do projeto:

### Linux
```bash
java -cp "out:lib/forms_rt.jar" GUI.Interface
```

### Windows (powershell)
```bash
java -cp "out;lib/forms_rt.jar" GUI.Interface
```

Na interface é possível escolher:

- Algoritmo: Diamond-Square ou Value Noise
- Semente: número inteiro (a mesma semente sempre gera o mesmo terreno)
- Altitudes: valores mínimo e máximo do terreno
- Tamanho da matriz: de 17×17 até 1025×1025
- Paleta de cores: 30 cores, 30 cores (alternativa), 60 cores ou escala de cinza
- Fator de sombreamento: ativa ou desativa o sombreamento

E os botões:

- Gerar terreno: cria e exibe a imagem
- Exportar imagem: salva a imagem em PNG
- Exportar terreno: salva a matriz de altitudes em TXT
- Importar terreno: carrega uma matriz de altitudes e a transforma em uma imagem

## Testes (com assert):
```bash
javac -cp "out" -d out $(find test -name "*.java")
java -ea -cp out terreno.TesteTerreno
java -ea -cp out gerador.TesteDiamondSquare
java -ea -cp out gerador.TesteValueNoise
java -ea -cp out gerador.TesteGeradorAltitude
java -ea -cp out saida.TesteSaidaFactory
java -ea -cp out saida.TesteSaidaImagem
java -ea -cp out saida.TesteSaidaTexto
```

## Dependências

- Java 14 ou superior

## Autores

- Leonardo Alencar de Aquino
- Arthur Victor Vieira Almeida
- Péricles Leon da Silva Filgueira