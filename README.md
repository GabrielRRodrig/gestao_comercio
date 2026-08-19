# Gestão Financeira - Pastelaria

Aplicativo Desktop (JavaFX + SQLite) para gestão de insumos, ficha técnica/precificação
de produtos, controle de pedidos (mesas/PDV) e relatórios financeiros.

## Arquitetura

- **MVC**
  - `model/` — Insumo, Produto, ProdutoInsumo, Mesa, ItemMesa, Gasto (regras de cálculo)
  - `dao/` — persistência em SQLite (arquivo `pastelaria.db`, criado automaticamente)
  - `controller/` — validações e orquestração entre DAO e View
  - `view/` — telas JavaFX (Java puro, sem FXML)
- **Banco de dados:** SQLite local (`pastelaria.db`), criado na raiz do projeto na primeira execução. Os dados **persistem** entre execuções.

## Requisitos

- **JDK 17 ou superior** instalado (Java 21 também funciona)
- **Maven** (o Eclipse já traz o m2e embutido, não precisa instalar nada extra)
- Conexão com a internet **na primeira vez** que abrir o projeto, para o Maven baixar as
  dependências (JavaFX e sqlite-jdbc) do Maven Central.

## Como importar e rodar no Eclipse

1. Abra o Eclipse.
2. `File > Import... > Maven > Existing Maven Projects`.
3. Selecione a pasta `pastelaria` (a que contém o `pom.xml`) e finalize.
4. Aguarde o Eclipse baixar as dependências (m2e faz isso automaticamente).
5. **Para rodar:** clique com o botão direito no projeto (ou no `pom.xml`) →
   `Run As > Maven build...` → em "Goals" digite:
   ```
   clean javafx:run
   ```
   e clique em `Run`.

   > O plugin `javafx-maven-plugin` já cuida do module-path do JavaFX para você —
   > por isso é a forma mais simples de rodar sem configurar VM Arguments manualmente.

### Alternativa: rodar via terminal (fora do Eclipse)

```bash
cd pastelaria
mvn clean javafx:run
```

### Alternativa: gerar um JAR executável

```bash
mvn clean package
java -jar target/gestao-pastelaria.jar
```
(O `pom.xml` já inclui o `maven-shade-plugin`, que empacota as dependências dentro do JAR.)

### Se preferir rodar a classe `Main` diretamente pelo Eclipse (Run As > Java Application)

Isso só funciona se você configurar VM Arguments manualmente, pois o JavaFX não faz mais
parte do JDK. Prefira sempre `mvn javafx:run` (passo acima) — é bem mais simples.

## Onde fica o banco de dados

O arquivo `pastelaria.db` é criado automaticamente na pasta em que a aplicação for
executada (raiz do projeto, se rodar via `mvn javafx:run`). Basta não apagar esse
arquivo para manter o histórico de insumos, produtos, mesas e gastos.

## Regras de cálculo implementadas (resumo)

**Insumo:**
```
custoPorUnidadeUtil = precoCompra / (quantidadeComprada * (rendimento% / 100))
custoPorcao         = custoPorUnidadeUtil * tamanhoPorcao
```

**Produto (ficha técnica):**
```
custoTotal     = soma do custo de cada insumo da ficha técnica
precoSugerido  = custoTotal * (1 + margem% / 100)
lucroUnitario  = precoVenda - custoTotal
```

**Mesa/Comanda:**
```
totalFaturado = soma (precoVenda * quantidade) de todos os itens
totalCusto    = soma (custoUnitario * quantidade) de todos os itens
lucro         = totalFaturado - totalCusto
```

**Dashboard:**
```
lucroBruto  = totalFaturado - CPV (custo dos produtos vendidos)
fluxoCaixa  = totalFaturado - totalGastos (despesas registradas na aba Gastos)
```

## Próximos passos sugeridos (não incluídos nesta versão)

- Autenticação/login de usuário
- Exportação de relatórios em PDF/Excel
- Gráficos no Dashboard (ex: com a lib `JFreeChart`)
- Backup automático do `pastelaria.db`
