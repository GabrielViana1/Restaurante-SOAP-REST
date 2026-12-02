# Restaurante SOA — SOAP × REST (versão simplificada)

O mesmo sistema de restaurante (mesas, categorias, produtos e pedidos) exposto de duas formas:

| Versão | Tecnologia | Endereço | Banco |
|---|---|---|---|
| **SOAP** | Metro (JAX-WS) no Tomcat 10.1 | `http://localhost:8080/restaurante` | `restaurante_soap` |
| **REST** | Spring Boot 4.1.2 + OpenAPI (springdoc) | `http://localhost:8081` | `restaurante_rest` |

Clientes:
- **Swing (desktop)**: administração + tela do garçom, conversa **só por SOAP**.
- **Cardápio web (celular)**: HTML/CSS/JS, **somente consulta**, lê JSON (`/api/public/cardapio`). Tem QR Code por mesa.
- **Swagger UI**: testa a API REST.

> Os dois bancos são separados: um pedido criado no SOAP **não** aparece no REST. Compartilhar código não é compartilhar dados.

---

## Arquitetura

```mermaid
flowchart LR
  subgraph SOAP["SOAP - localhost:8080/restaurante"]
    SW["Swing (admin + garçom)"] -->|SOAP/XML| EP["Endpoints SOAP (Metro)"]
    CEL1["Celular: cardápio"] -->|HTTP/JSON| BFF["CardapioServlet (BFF)"]
    EP --> R1["Restaurante (regras)"]
    BFF --> R1
    R1 --> J1["JdbcRepositorio"] --> DB1[("restaurante_soap")]
  end
  subgraph REST["REST - localhost:8081"]
    SG["Swagger UI"] -->|HTTP/JSON| CT["Controllers Spring"]
    CEL2["Celular: cardápio"] -->|HTTP/JSON| CT
    CT --> R2["Restaurante (regras)"]
    R2 --> J2["JdbcRepositorio"] --> DB2[("restaurante_rest")]
  end
```

### Camadas (Clean Architecture simplificada) — módulo `restaurante-core`

| Camada | Pacote | O que tem |
|---|---|---|
| Domínio | `dominio` | `Mesa`, `Categoria`, `Produto`, `Pedido`, `ItemPedido` + cálculos (subtotal, total). Não conhece banco nem SOAP/REST. |
| Aplicação | `aplicacao` | `Restaurante` (casos de uso e **todas as regras**) e a interface `Repositorio` (porta). |
| Infraestrutura | `infraestrutura` | `JdbcRepositorio` (SQL com JDBC) e `QrCode` (ZXing). |
| Entradas | outros módulos | Endpoints SOAP e Controllers REST: recebem, chamam `Restaurante` e respondem. |

Dependências: `aplicacao → dominio`, `infraestrutura → aplicacao + dominio`. A aplicação usa a **interface** `Repositorio`, nunca o JDBC direto (por isso o teste usa um repositório em memória).

### Regras de negócio (classe `Restaurante`)
- Só abre pedido em mesa **LIVRE**; ao abrir, a mesa fica **OCUPADA**.
- Item: só em pedido **ABERTO**, produto **disponível**, quantidade 1–100. Nome e preço são **copiados** do produto (mudar o preço depois não altera contas antigas).
- **Fechar** exige ao menos 1 item; **cancelar** pode estar vazio. Os dois liberam a mesa.
- Pedido FECHADO/CANCELADO não aceita alterações.
- Não exclui mesa ocupada ou com histórico, categoria com produtos, nem produto já vendido.
- Cardápio público mostra só produtos disponíveis de categorias ativas.

### Módulos Maven

```
laboratorio-restaurante-soa/
├── pom.xml                        agregador (Java 17)
├── banco/criar-bancos.sql         cria os 2 bancos, usuário, tabelas e dados de exemplo
├── restaurante-core/              domínio + regras + JDBC + QR  (+ teste JUnit)
├── restaurante-soap-contrato/     interfaces @WebService (contrato SOAP)
├── restaurante-soap-servidor/     WAR: endpoints SOAP, BFF do cardápio, páginas web
├── restaurante-desktop/           Swing (cliente SOAP)
└── restaurante-rest/              Spring Boot REST + Swagger + cardápio
```

---

## Como executar

### Pré-requisitos
JDK 17, Eclipse (Enterprise Java/Web), Maven, Tomcat 10.1 e MySQL 8.4 (ou XAMPP/MariaDB).

### 1. Banco de dados
1. Inicie o MySQL (no XAMPP: **Start** em MySQL e Apache).
2. Abra `http://localhost/phpmyadmin` → aba **SQL** → cole o conteúdo de `banco/criar-bancos.sql` → **Executar** (rode **uma vez só**).
3. Usuário criado: `restaurante` / senha `restaurante123`. Se trocar a senha, altere também:
   - `restaurante-soap-servidor/src/main/resources/db.properties`
   - `restaurante-rest/src/main/resources/application.properties`

### 2. Importar no Eclipse
**File → Import → Maven → Existing Maven Projects** → selecione a pasta `laboratorio-restaurante-soa` → marque todos → Finish.
Depois: botão direito no projeto `laboratorio-restaurante` → **Run As → Maven install** (deve terminar em `BUILD SUCCESS` e rodar os testes do core).

### 3. Subir o SOAP (Tomcat)
1. Aba **Servers** → botão direito no Tomcat 10.1 → **Add and Remove…** → adicione `restaurante-soap-servidor`.
2. Confira o contexto: duplo clique no Tomcat → aba **Modules** → Path deve ser `/restaurante` (o POM já configura isso; edite se aparecer outro).
3. Start. Teste no navegador:
   - `http://localhost:8080/restaurante/` (página com os links)
   - `http://localhost:8080/restaurante/soap/pedidos?wsdl` (WSDL gerado)
   - `http://localhost:8080/restaurante/cardapio/index.html?mesa=1`
   - `http://localhost:8080/restaurante/api/public/qr?mesa=1` (QR Code)

> Alternativa sem Eclipse: `mvn clean install` e copie `restaurante-soap-servidor/target/restaurante.war` para `TOMCAT/webapps`.

### 4. Abrir o Swing
Com o Tomcat rodando: `restaurante-desktop` → `App.java` → **Run As → Java Application**.
Fluxo para testar: aba **Garçom** → escolha a Mesa 1 → *Abrir pedido* → adicione itens → *Fechar conta*. Tente abrir outro pedido na mesma mesa para ver a regra funcionando.

### 5. Subir o REST
`restaurante-rest` → `RestauranteApplication.java` → **Run As → Java Application** (ou `mvn -pl restaurante-rest spring-boot:run`).
- Swagger: `http://localhost:8081/swagger-ui.html`
- OpenAPI (JSON): `http://localhost:8081/v3/api-docs`
- Cardápio: `http://localhost:8081/cardapio/index.html?mesa=1`

Roteiro no Swagger:
1. `POST /api/pedidos` com `{"mesaId": 1}` → 201 (anote o `id`).
2. `POST /api/pedidos/{id}/itens` com `{"produtoId": 1, "quantidade": 2}` → total calculado.
3. `POST /api/pedidos/{id}/fechamento` → FECHADO, mesa liberada.
4. Repita o passo 1 duas vezes → a segunda dá **422** com a mensagem da regra.

### Endpoints REST

| Método | Caminho | Descrição |
|---|---|---|
| GET/POST | `/api/mesas` | listar / cadastrar |
| GET/PUT/DELETE | `/api/mesas/{id}` | buscar / alterar / excluir |
| GET/POST | `/api/categorias` · `/api/produtos` | idem |
| GET/PUT/DELETE | `/api/categorias/{id}` · `/api/produtos/{id}` | idem |
| GET/POST | `/api/pedidos` | listar / abrir (`{"mesaId":1}`) |
| GET | `/api/pedidos/{id}` | consultar com itens e total |
| POST | `/api/pedidos/{id}/itens` | adicionar item |
| DELETE | `/api/pedidos/{id}/itens/{itemId}` | remover item |
| POST | `/api/pedidos/{id}/fechamento` · `/cancelamento` | fechar / cancelar |
| GET | `/api/public/cardapio` · `/api/public/qr?mesa=N` | cardápio público / QR |

Erros: **404** (não encontrado) e **422** (regra violada), sempre com `{"mensagem": "..."}`.
No SOAP, os mesmos erros chegam como **SOAP Fault** com a mesma mensagem.

---

## SOAP × REST (resumo para o relatório)

| | SOAP | REST |
|---|---|---|
| Contrato | WSDL (gerado das interfaces `@WebService`) | OpenAPI 3 (gerado pelo springdoc) |
| Formato | XML (envelope SOAP) | JSON |
| Operações | métodos (`abrirPedido`, `fecharPedido`) | recursos + verbos HTTP (`POST /api/pedidos/{id}/fechamento`) |
| Erros | SOAP Fault | código HTTP (404, 422) + JSON |
| Servidor | WAR no Tomcat externo | JAR com servidor embutido |
| Navegador | precisa de um BFF (JSON) | consome direto |

## Simplificações em relação ao roteiro completo
Para manter o projeto enxuto: sem autenticação (HTTP Basic/papéis ADMIN e GARÇOM), sem Flyway (tabelas criadas pelo script SQL), WSDL gerado a partir do código (*code-first*) em vez de escrito à mão, sem SwingWorker, e o cardápio web duplicado nos dois projetos (mesmos 3 arquivos).
