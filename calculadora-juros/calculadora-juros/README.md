# Calculadora de Juros Simples e Compostos (Java + JavaFX)

## Requisitos
- JDK 17 ou superior
- Visual Studio Code com o **Extension Pack for Java**
- Maven 3.8+ (apenas para rodar pelo terminal)

## Como executar
1. Extraia o ZIP e abra a pasta `calculadora-juros` no VS Code (Arquivo > Abrir Pasta).
2. Aguarde a importação do projeto Maven (na primeira vez baixa as dependências).
3. Pressione **F5**, ou no terminal: `mvn javafx:run`

Testes: `mvn test`

## Fórmulas
- Simples: `M = C * (1 + i * n)`
- Composto: `M = C * (1 + i)^n`
- Juros: `J = M - C`

Quando a taxa e o prazo usam unidades diferentes, `n` é convertido para a unidade da taxa.
Nos juros simples isso equivale à taxa proporcional; nos compostos, à taxa equivalente.
Ex.: 12% ao ano por 6 meses dá R$ 60,00 (simples) e R$ 58,30 (composto) sobre R$ 1.000,00.

## Estrutura
- `Juros.java`: cálculos
- `Entrada.java`: leitura e validação dos campos
- `App.java`: interface
- `estilo.css`: tema escuro
