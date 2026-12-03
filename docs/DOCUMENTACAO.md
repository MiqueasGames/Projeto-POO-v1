# Agenda de Bandas Autorais — Rio do Sul e região

Projeto da disciplina **Programação Orientada a Objetos 1** (IFC – Campus Rio do Sul).
Linguagem: Java · Banco: MySQL (JDBC) · Interface: console · Padrão: MVC 1.0 com **BO / DAO / DTO** (Aula 14).

---

## Duas áreas de acesso (atualização)

Esta seção vale sobre o que, no restante do texto, ainda descreve só o login do estabelecimento ou o menu "Cadastros".

| Área | O que faz |
|------|-----------|
| **Banda** | cadastro e login próprios; cadastra shows (inclusive em local sem conta no sistema); remarca, altera e cancela os shows da banda; edita dados, integrantes e senha |
| **Contratante** | cadastro e login; vê a agenda de todas as bandas; contrata em data livre; remarca, altera e cancela o que contratou; edita dados e senha |

* Cancelar exige motivo, fica no histórico e libera a data. Shows passados ou cancelados não podem ser alterados.
* Uma banda tem no máximo um show agendado por data.
* Os relatórios por cidade e por estabelecimento não contam os shows cadastrados pela própria banda.
* **Já tinha o banco antigo?** Execute uma vez `banco/04_atualizar_banco_existente.sql`. Banco novo: `banco/00_workbench_tudo_em_um.sql` (apaga e recria).
* Logins de teste (senha `123456`): bandas `nevoadovale`, `rioacima`, `polvoralenta`, `marebaixa`, `pontevelha`, `cinzaazul`; contratantes `bardovale`, `vilarock`, `pubrioverde`, `cafetaio`.

## 1. Tema

Sistema de agenda para **bandas autorais de Rio do Sul e região**: mostra quando e onde cada banda vai tocar,
permite conferir a disponibilidade de uma banda em uma data e consultar quem são os integrantes de cada banda
(instrumentos que tocam e outras bandas em que participam).

## 2. Descrição do problema

Bandas autorais da região costumam combinar apresentações por mensagens soltas: ninguém sabe ao certo se a banda
está livre numa data, o mesmo músico pode ser chamado por duas bandas no mesmo dia e o estabelecimento não tem
uma visão única dos shows da cidade. O sistema centraliza essas informações.

**Quem usa:** o *estabelecimento* (bar, pub, casa de shows, café cultural) que quer contratar uma banda.

**Fluxo principal**

1. O programa inicia com o **login do estabelecimento** (ou o cadastro, se for a primeira vez).
2. O estabelecimento consulta as bandas, seus integrantes e a agenda.
3. Escolhe uma banda e uma data; o sistema informa se a banda está **disponível**
   (e, se não estiver, sugere as próximas datas livres).
4. Estando vaga, o **próprio estabelecimento marca o evento** e adiciona os detalhes (horário, couvert, observações).
5. Depois pode alterar os detalhes ou **cancelar** — o cancelamento libera a data da banda.

### Requisitos funcionais

| # | Requisito | Onde está |
|---|-----------|-----------|
| RF1 | Login do estabelecimento (e cadastro de novos) | `Main`, `EstabelecimentoBO.autenticar/inserir` |
| RF2 | Informar datas e locais em que cada banda vai tocar | menu 5 (agenda da banda) e 7 (próximos shows) |
| RF3 | Conferir a disponibilidade da banda em uma data | menu 2, `BandaBO.verificarDisponibilidade` |
| RF4 | Ver os membros da banda e o(s) instrumento(s) de cada um | menu 1 (ficha da banda) e 6 (músicos) |
| RF5 | Ver se o músico participa de mais de uma banda | ficha da banda, menu 6 (opção 3) |
| RF6 | Estabelecimento agenda o evento se a data estiver vaga e adiciona detalhes | menu 3, `EventoBO.agendar` |
| RF7 | Alterar detalhes e cancelar os próprios eventos | menu 4 |
| RF8 | Cadastrar bandas, músicos e instrumentos | menu 9 |
| RF9 | Relatórios e gráficos | menu 8 |

### Regras de negócio

* **RN1** — Uma banda só pode ter **um evento agendado por data**. Evento cancelado libera a data.
* **RN2** — Não se agenda evento em data passada.
* **RN3** — Toda banda tem **1..\* músicos**; todo músico toca **1..\* instrumentos** (garantido na BO e em transação).
* **RN4** — O login do estabelecimento é único; a senha tem no mínimo 6 caracteres e é guardada como **hash PBKDF2 com salt**.
* **RN5** — O estabelecimento só altera/cancela **eventos que ele mesmo criou**.
* **RN6** — Banda ou estabelecimento com histórico de eventos não podem ser excluídos; instrumento em uso não pode ser excluído;
  o último integrante de uma banda não pode ser removido.

---

## 3. Diagrama de classes (UML — PlantUML)

Arquivo: [`diagrama-classes.puml`](diagrama-classes.puml). Ele parte do diagrama já elaborado
(Banda, Estabelecimento, Músico, Instrumento e Evento, com as mesmas associações e multiplicidades)
e foi **revisado e complementado**. Nada foi removido do diagrama original.

### O que foi complementado e por quê

| Mudança | Motivo |
|---------|--------|
| `codigo: int` em todas as classes | O padrão DTO/DAO da Aula 14 identifica cada registro por `codigo` (chave primária). Sem ele não há como persistir/relacionar. |
| `Estabelecimento.senha` → **`senhaHash`** + `definirSenha()` | Senha nunca deve ser gravada em texto puro. `autenticar(login, senha)` foi mantido, comparando com o hash. |
| `Instrumento.tipo: String` → **enum `TipoInstrumento`** | Conjunto fixo de valores; o compilador impede erros de digitação (Aula 15 – Enum). |
| Novo enum **`StatusEvento`** (AGENDADO/CANCELADO) e `Evento.cancelar()` | Sem status, cancelar um show obrigaria apagar o registro e perder o histórico (e os relatórios). Só evento AGENDADO bloqueia a data (RN1). |
| `Banda.removerMembro()` e `Banda.adicionarEvento()` | O primeiro completa o par com `adicionarMembro`; o segundo é usado por `Estabelecimento.agendarEvento` para registrar o evento na agenda da banda. |
| `Musico.participaDeMaisDeUmaBanda()` | Requisito explícito do tema ("se participam de mais de alguma banda"). |
| Regras de `Estabelecimento.agendarEvento()` documentadas: data futura + banda disponível; caso contrário lança **`NegocioException`** | É o método central do sistema; a exceção (Aula 18) permite mostrar ao usuário o motivo exato da recusa. |
| Dependências `Estabelecimento ..> Evento <<create>>` e `..> NegocioException <<throws>>` | Tornam visível a relação de dependência (Aula 12) que já existia no código. |
| Nome `Músico` → `Musico` | Identificadores Java sem acento. |

### Decisões mantidas do diagrama original

* **Agregação** `Banda <>-- Músico` (0..\* × 1..\*): o músico existe independentemente da banda e pode estar em várias.
* **Associação** `Músico -- Instrumento` (0..\* × 1..\*): instrumentos formam um catálogo compartilhado.
* `Banda 1 — 0..* Evento` e `Estabelecimento 1 — 0..* Evento`: o evento liga as duas pontas.
* `tempoAtividade: int` (em anos), listas `membros` / `agendaEventos` / `bandas` / `instrumentos`.

### Camadas (MVC 1.0)

Arquivo: [`diagrama-camadas.puml`](diagrama-camadas.puml) — mostra como as classes do UML (DTO) se relacionam com BO, DAO e View.

> **Como as classes do UML viram código:** os métodos do diagrama que só dependem de dados já carregados
> (`verificarDisponibilidade`, `adicionarMembro`, `listarAgenda`, `agendarEvento`, `autenticar`...) ficam nas próprias
> classes DTO, como no UML. Quem busca e grava no banco é a BO/DAO — por exemplo, `EventoBO.agendar` carrega a banda
> com a agenda, chama `Estabelecimento.agendarEvento` e só então grava.

---

## 4. Diagrama Entidade-Relacionamento

Arquivo PlantUML: [`der.puml`](der.puml) · Script SQL: [`../banco/01_schema.sql`](../banco/01_schema.sql)

```mermaid
erDiagram
    ESTABELECIMENTO ||--o{ EVENTO : promove
    BANDA ||--o{ EVENTO : "se apresenta em"
    BANDA ||--|{ BANDA_MUSICO : tem
    MUSICO ||--o{ BANDA_MUSICO : integra
    MUSICO ||--|{ MUSICO_INSTRUMENTO : toca
    INSTRUMENTO ||--o{ MUSICO_INSTRUMENTO : "e tocado por"

    ESTABELECIMENTO {
        int codigo PK
        varchar nome
        varchar cidade
        varchar endereco
        varchar login UK
        varchar senha_hash
    }
    BANDA {
        int codigo PK
        varchar nome UK
        varchar genero_musical
        int tempo_atividade
    }
    MUSICO {
        int codigo PK
        varchar nome
    }
    INSTRUMENTO {
        int codigo PK
        varchar nome UK
        varchar tipo
    }
    EVENTO {
        int codigo PK
        date data_evento
        time horario
        varchar detalhes
        varchar status
        int banda_codigo FK
        int estabelecimento_codigo FK
    }
    BANDA_MUSICO {
        int banda_codigo PK,FK
        int musico_codigo PK,FK
    }
    MUSICO_INSTRUMENTO {
        int musico_codigo PK,FK
        int instrumento_codigo PK,FK
    }
```

**Do UML para o relacional**

* As duas associações **N:N** do UML (Banda–Músico e Músico–Instrumento) viram as tabelas de junção
  `banda_musico` e `musico_instrumento`, com chave primária composta (impede duplicidade).
* `Evento.banda` e `Evento.estabelecimento` viram as chaves estrangeiras de `evento`.
* Os enums são gravados pelo nome (`'CORDA'`, `'AGENDADO'`...), com `CHECK` no banco.
* Integridade referencial: `banda_musico` e `musico_instrumento` apagam em cascata junto com banda/músico;
  `evento` e o uso de instrumento são `RESTRICT` — não se perde histórico por acidente.
* O índice `(banda_codigo, data_evento)` acelera a consulta de disponibilidade.
* As multiplicidades **1..\*** não podem ser expressas em DDL; são garantidas na camada BO, com gravação em
  **transação** (músico + instrumentos, banda + integrantes são gravados juntos ou não são gravados).

---

## 5. Persistência: padrão BO / DAO / DTO (Aula 14)

```
com.classes
 ├─ DTO      Instrumento, Musico, Banda, Estabelecimento, Evento, ItemRelatorio, TipoInstrumento, StatusEvento
 ├─ DAO      InstrumentoDAO, MusicoDAO, BandaDAO, EstabelecimentoDAO, EventoDAO, RelatorioDAO
 ├─ BO       InstrumentoBO, MusicoBO, BandaBO, EstabelecimentoBO, EventoBO, RelatorioBO
 ├─ Conexao  Conexao                 (JDBC / MySQL)
 ├─ Excecao  NegocioException
 ├─ Util     Datas, SenhaUtil, Validacao
 └─ View     Main, MenuPrincipal, MenuCadastros, MenuRelatorios, Console, Selecao, Impressora, Grafico
```

| Camada | Responsabilidade | Exemplo |
|--------|------------------|---------|
| **DTO** | Transportar os dados entre camadas e conter o comportamento do próprio objeto | `Banda.verificarDisponibilidade(data)` |
| **BO** | Regras de negócio, validações, montagem de objetos completos; **não** conhece SQL | `EventoBO.agendar(...)` |
| **DAO** | Todo o SQL (`PreparedStatement`), um DAO por entidade | `EventoDAO.pesquisarPorBanda(...)` |
| **View** | Menus de console; **só** chama BO | `MenuPrincipal` |

Os DAOs seguem os mesmos nomes de método da aula (`inserir`, `alterar`, `excluir`, `procurarPorCodigo`,
`procurarPor…`, `existe`, `pesquisarTodos`, `montarLista`) e retornam `boolean`/objeto/lista da mesma forma.
Diferenças em relação ao exemplo `Marca`, e por quê:

* **try-with-resources**: fecha `Connection`/`PreparedStatement`/`ResultSet` mesmo quando ocorre erro (no exemplo, uma exceção deixava a conexão aberta).
* **Chave gerada**: após o `INSERT`, o `codigo` gerado pelo MySQL é copiado para o DTO.
* **Transações** em `MusicoDAO.inserir` e `BandaDAO.inserir` (grava a entidade e os vínculos juntos).
* **Tabelas de junção** tratadas nos DAOs (`listarInstrumentos`, `listarMembros`, `adicionarMembro`...).
* **Sem N+1 nos eventos**: `EventoDAO` usa `JOIN` e já devolve banda e estabelecimento.
* **Carga controlada do grafo**: `Banda → Músico → Banda` poderia gerar ciclo infinito. Os DAOs devolvem objetos "rasos"
  (sem listas) e a BO monta o grafo em um nível (`BandaBO.carregarCompleta`).
* A BO lança `NegocioException` com mensagem clara para violações de regra (em vez de só devolver `false`).

### Fluxo de "agendar evento"

```
MenuPrincipal ─► EventoBO.agendar(estab, banda, data, hora, detalhes)
                   ├─ BandaBO.procurarPorCodigo()          carrega banda + agenda (BandaDAO, MusicoDAO, EventoDAO)
                   ├─ Estabelecimento.agendarEvento()      data futura? banda disponível? → cria Evento
                   ├─ EventoDAO.existe()                   reconfere no banco (outro agendamento simultâneo)
                   └─ EventoDAO.inserir()                  grava e devolve o código gerado
```

### Segurança e robustez

* Senhas com **PBKDF2-HmacSHA256, 65.536 iterações e salt aleatório** (`SenhaUtil`); o hash não fica na sessão.
* Todo SQL usa **`PreparedStatement`** com parâmetros (sem concatenar dados do usuário → sem SQL injection).
* Mensagem de login única para "usuário inexistente" e "senha errada"; máximo de 3 tentativas por acesso.
* Entradas inválidas (número, data, hora) são tratadas com exceções e o programa pergunta de novo (Aula 18).
* Datas validadas em modo `STRICT` (31/02 é rejeitado).

---

## 6. Dados que podem ser extraídos do sistema

Menu **8 – Relatórios e gráficos** (gráfico de barras em texto + total + **exportação para CSV**, que abre no Excel/Planilhas).

| Relatório | Pergunta que responde | Quem usa |
|-----------|-----------------------|----------|
| Shows por mês (12 meses) | Quando a cena está mais aquecida? Há meses vazios para ocupar? | estabelecimentos, bandas |
| Shows por dia da semana | Quais dias concentram os shows? | estabelecimentos |
| Shows por cidade | Como a cena se distribui pela região? | produtores, poder público/cultura |
| Shows por estabelecimento | Quais casas mais apoiam a música autoral? | bandas |
| Ranking de bandas | Quais bandas mais se apresentam (e quais estão paradas)? | estabelecimentos, bandas |
| Agendados × cancelados | Qual a taxa de cancelamento? | todos |
| Bandas por gênero | Qual a diversidade musical da região? | curadoria de eventos |
| Músicos por instrumento | Faltam baixistas? Sobram guitarristas? | músicos formando banda |
| Músicos em mais de uma banda | Quem tem agenda mais disputada (risco de conflito)? | bandas |

Também são consultas do dia a dia: **agenda de uma banda**, **próximos shows da região** e **próximas datas livres** de uma banda.

Evoluções possíveis a partir dos mesmos dados: taxa de ocupação por banda no mês, tempo médio entre shows,
estabelecimentos que repetem a contratação da mesma banda, mapa de calor de datas livres, gráficos em JavaFX/JFreeChart
(a camada `RelatorioBO` já devolve `List<ItemRelatorio>`, pronta para alimentar qualquer biblioteca de gráfico).

---

## 7. Como executar (com MySQL Workbench)

**Requisitos:** JDK 11 ou superior · MySQL Server + MySQL Workbench · driver JDBC `mysql-connector-j` 8.x.

### 7.1 Criar o banco no MySQL Workbench

1. Abra o Workbench e clique na sua conexão (ex.: *Local instance MySQL80*); digite a senha.
2. Menu **File → Open SQL Script…** e escolha **`banco/00_workbench_tudo_em_um.sql`**
   (estrutura + dados de exemplo em um único arquivo, pois o Workbench não executa o comando `SOURCE`).
3. Execute o script **inteiro** com o ícone do **raio** (`Ctrl+Shift+Enter`).
   *(O raio com o cursorzinho executa só a linha atual — não use esse.)*
4. No painel **Schemas**, clique em **Refresh (⟳)**: deve aparecer `agenda_bandas` com **7 tabelas**.
5. Confira: abra `banco/03_consultas_workbench.sql`, selecione a consulta 0 e use `Ctrl+Enter`.

> O script apaga e recria o banco `agenda_bandas` — pode ser executado de novo sempre que quiser voltar aos dados de exemplo.
> Para criar só a estrutura (sem dados), use `banco/01_schema.sql`.

**Gerar o DER pelo próprio Workbench (opcional):** menu **Database → Reverse Engineer…**, escolha a conexão e o schema
`agenda_bandas`; o Workbench monta o *EER Diagram* a partir do banco — serve de conferência com o `der.puml`.

### 7.2 Configurar a conexão do Java

Abra o arquivo **`banco.properties`** (na pasta raiz do projeto) e preencha com **os mesmos dados da conexão do Workbench**
(na tela inicial do Workbench, o cartão da conexão mostra o endereço e o usuário; a senha é a que você digita ao entrar):

```properties
host=127.0.0.1
porta=3306
usuario=root
senha=SUA_SENHA_AQUI
```

Variáveis de ambiente (`AGENDA_DB_HOST`, `AGENDA_DB_PORTA`, `AGENDA_DB_USUARIO`, `AGENDA_DB_SENHA`), se existirem, têm prioridade sobre o arquivo.
Opcional: no fim do script SQL há 2 linhas comentadas para criar o usuário `agenda` (senha `agenda123`), exclusivo do projeto.

### 7.3 Driver JDBC

O Workbench **não** traz o driver que o Java usa. Baixe o **Connector/J** em <https://dev.mysql.com/downloads/connector/j/>
(opção *Platform Independent* → arquivo `.zip`), extraia o `mysql-connector-j-8.x.x.jar` e copie para a pasta **`lib/`**.
Use a versão **8.x** (compatível com o MySQL 8 do Workbench).

### 7.4 Compilar e executar

* **Terminal:** `./compilar.sh` e `./executar.sh` (Windows: `compilar.bat` e `executar.bat`). Execute-os **na pasta raiz do projeto**.
* **Eclipse:** *File → New → Java Project* → copie a pasta `src` para o projeto → *botão direito no projeto → Build Path → Add External Archives…* e escolha o `.jar`
  → coloque o `banco.properties` na raiz do projeto → execute `com.classes.View.Main` (*Run As → Java Application*).
* **IntelliJ / VS Code:** adicione o `.jar` como biblioteca do projeto e execute `com.classes.View.Main` com a pasta raiz como diretório de trabalho.

**Logins de teste** (senha de todos: `123456`): `bardovale`, `vilarock`, `pubrioverde`, `cafetaio`.

### 7.5 Problemas comuns

O programa já diagnostica e diz o que fazer, mas em resumo:

| Mensagem | Causa | Solução |
|----------|-------|---------|
| *Acesso negado para o usuário…* | usuário/senha diferentes dos do Workbench | corrija `banco.properties` |
| *O banco 'agenda_bandas' não existe* | script ainda não executado | execute `00_workbench_tudo_em_um.sql` no Workbench |
| *Não foi possível alcançar o servidor MySQL…* | serviço desligado ou porta diferente | ligue o serviço do MySQL; confira a porta (padrão 3306) |
| *Driver do MySQL não encontrado* | `.jar` fora da pasta `lib/` / do Build Path | copie o `.jar` (ver 7.3) |
| Acentos trocados por `?` no console | console fora de UTF-8 | use os scripts `executar` (já ajustam) ou, no Eclipse, *Run Configurations → Common → Encoding: UTF-8* |

### Roteiro de teste sugerido

1. Entrar como `bardovale` → menu **1** → ver a ficha de *Névoa do Vale* (Carla toca também em *Rio Acima*).
2. Menu **2** → *Névoa do Vale* em uma data que já tem show (veja no menu 5) → "indisponível" + datas livres sugeridas.
3. Menu **3** → agendar a mesma banda em uma data livre → confirmar → evento criado.
4. Menu **3** de novo na mesma data → recusado. Menu **4** → cancelar o evento → a data volta a ficar livre.
5. Menu **8** → *Shows por mês* → exportar CSV (gera `relatorios/*.csv`).

### Testes automatizados

`tests/com/classes/View/TesteSistema.java` verifica, **sem precisar de banco**, as regras de domínio (disponibilidade,
agendamento, cancelamento, agregação Banda–Músico), hash de senha, validação de datas, validações e formatação.
```bash
javac -encoding UTF-8 -cp out -d out-tests tests/com/classes/View/TesteSistema.java
java -cp out:out-tests com.classes.View.TesteSistema
```

---

## 8. Conceitos das aulas aplicados

| Aula | Aplicação no projeto |
|------|----------------------|
| 3 · Entrada e saída | `Console` (Scanner, `print`/`println`) |
| 4 · Seleção / 5 · Repetição | menus com `switch`, laços de validação de entrada |
| 6 · Vetor/matriz · 13 · Collection List | `List<Musico>`, `List<Evento>`, `ArrayList`, ordenação da agenda |
| 7 · Métodos · 9 · Construtores e métodos de acesso | construtores sobrecarregados e getters/setters nos DTOs |
| 10 · final / static | `final String NOMEDATABELA`, constantes de classe, utilitários estáticos |
| 11 · Datas | `LocalDate`, `LocalTime`, `DateTimeFormatter` em `Datas` |
| 12 · Associação, agregação, dependência | `Banda <>-- Músico`, associações com `Evento`, dependências no UML |
| 14 · MVC, BO, DAO, DTO, JDBC | toda a estrutura de camadas e persistência |
| 15 · Enum | `TipoInstrumento`, `StatusEvento` |
| 18 · Tratamento de exceção | `NegocioException`, `try/catch` na View e nos DAOs |

## 9. Limitações conhecidas e próximos passos

* **Cadastros abertos:** qualquer estabelecimento logado pode cadastrar bandas/músicos. Num sistema real, as bandas teriam
  seu próprio perfil de acesso (e o estabelecimento só consultaria e agendaria).
* **Um show por banda por dia** (RN1). Se for comum haver dois shows no mesmo dia, bastaria trocar a regra de data por data + faixa de horário.
* **Concorrência:** a reconferência no banco reduz, mas não elimina, a chance de dois agendamentos simultâneos na mesma data;
  uma chave única condicional (coluna gerada) no MySQL 8 fecharia essa brecha.
* O driver `com.mysql.cj.jdbc.Driver` é o do Connector/J 8 (o `com.mysql.jdbc.Driver` do exemplo da aula é a versão antiga).
* Interface de console; a camada View pode ser trocada por Swing/JavaFX/Web sem mexer em BO/DAO/DTO — que é exatamente o objetivo do MVC.
