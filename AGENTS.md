# AGENTS.md

## Contexto do Projeto
Aplicativo Android nativo em **Kotlin** desenvolvido com foco em código limpo, baixo acoplamento e testabilidade.
Este arquivo orienta agentes de IA (Cursor CLI / Cloud Agents) que executam tarefas enviadas pelo Jira no CI.

## Stack & Arquitetura
- **Linguagem:** Kotlin (Java 17)
- **UI:** Jetpack Compose (Material 3)
- **Arquitetura:** Clean Architecture + MVVM (separação clara entre `ui`, `domain` e `data`)
- **Persistência local:** Room Database (offline-first), quando aplicável
- **Injeção de dependência:** Koin (seguir o padrão já existente no projeto; não introduzir Hilt ou outra lib de DI)
- **Assincronicidade:** Kotlin Coroutines / Flow

## Comandos de Validação (Obrigatórios)
Sempre valide suas alterações antes de finalizar a tarefa usando os mesmos comandos do GitHub Actions:
- Testes unitários: `./gradlew test`
- Android Lint: `./gradlew lint`
- Build de debug: `./gradlew assembleDebug`

## Fluxo de Trabalho para Tarefas do Jira
1. Leia o título e a descrição da tarefa com atenção antes de editar arquivos.
2. Inspecione os arquivos existentes relacionados à funcionalidade para seguir exatamente o mesmo padrão de nomes, pacotes e estilo do repositório.
3. Faça a **menor alteração necessária** para cumprir o escopo da tarefa — evite refatorações não solicitadas.
4. Crie ou atualize **testes unitários** cobrindo a nova regra de negócio ou correção de bug.
5. Rode `./gradlew test`, `./gradlew lint` e `./gradlew assembleDebug` até que todos passem (ou corrija apenas os erros introduzidos por você).

## Convenções de Código
- Mantenha funções curtas e com responsabilidade única.
- Não deixe lógica de negócio dentro de Composables ou `Activity`/`Fragment`.
- Strings visíveis ao usuário devem ficar em `res/values/strings.xml`, nunca hardcoded na UI.
- Não ignore erros silenciosamente (`try/catch` vazio é proibido).
- Comente apenas o "porquê" de decisões não óbvias, nunca o óbvio.

## O que NÃO fazer
- **Não** altere `.github/workflows/` nem arquivos de configuração do Gradle/CI, a menos que a tarefa peça explicitamente.
- **Não** adicione novas dependências em `build.gradle.kts` sem necessidade real ou sem estar descrito na tarefa.
- **Não** comite chaves de API, senhas, tokens ou arquivos locais (como `local.properties`).
- **Não** remova ou desabilite testes existentes apenas para fazer o build passar.
- **Não** altere arquivos fora do escopo da tarefa do Jira.