# Agenda de Bandas Autorais — Rio do Sul e região

Sistema em Java (console + MySQL/JDBC) para agendar bandas autorais, conferir disponibilidade e consultar integrantes.
Arquitetura MVC 1.0 com BO/DAO/DTO (POO 1 – IFC Rio do Sul).

* **Documentação completa** (tema, problema, UML, DER, persistência, relatórios): [`docs/DOCUMENTACAO.md`](docs/DOCUMENTACAO.md)
* Diagramas PlantUML: `docs/diagrama-classes.puml`, `docs/diagrama-camadas.puml`, `docs/der.puml`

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

## Execução rápida com MySQL Workbench

1. **Workbench:** abra sua conexão → *File → Open SQL Script…* → `banco/00_workbench_tudo_em_um.sql` → execute com o raio (`Ctrl+Shift+Enter`).
2. **Senha:** edite `banco.properties` (raiz do projeto) com o mesmo usuário/senha da conexão do Workbench.
3. **Driver:** copie o `mysql-connector-j-8.x.x.jar` para a pasta `lib/` ([download](https://dev.mysql.com/downloads/connector/j/) → *Platform Independent*).
4. **Rodar:** `./compilar.sh` e `./executar.sh` (Windows: `compilar.bat` e `executar.bat`), ou, na IDE, execute `com.classes.View.Main`.

Login de teste: `bardovale` / `123456`.
Consultas prontas para o Workbench: `banco/03_consultas_workbench.sql`.
