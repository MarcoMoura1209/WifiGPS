# Wifi GPS: plano de sprints

Dec 14, 2026 · @João Luiz

São 11 sprints de duas semanas: o MVP fica pronto em 21/02/2027 e a publicação na Play Store é prevista para 16/05/2027.

Ponto de partida: a camada de dados, a criptografia e o Hilt estão prontos e o build passa. Faltam telas, navegação, localização e exportação. A duração das sprints é uma premissa, a ajustar conforme o tempo disponível por semana.

| Sprint | Período                | Entrega                       | Etapa  |
| ------ | ----------------------- | ----------------------------- | ------ |
| 1      | 14/12 a 27/12/2026      | Lista e cadastro de redes     | MVP    |
| 2      | 28/12/2026 a 10/01/2027 | Localização e distância    | MVP    |
| 3      | 11/01 a 24/01/2027      | Seta de direção e senhas    | MVP    |
| 4      | 25/01 a 07/02/2027      | Exportar e importar           | MVP    |
| 5      | 08/02 a 21/02/2027      | Estabilização e versão 1.0 | MVP    |
| 6      | 22/02 a 07/03/2027      | Abrir em mapas e biometria    | Extras |
| 7      | 08/03 a 21/03/2027      | Mapa offline                  | Extras |
| 8      | 22/03 a 04/04/2027      | Conectar pelo app             | Extras |
| 9      | 05/04 a 18/04/2027      | Captura automática           | Fase 2 |
| 10     | 19/04 a 02/05/2027      | Preparação e teste fechado  | Fase 3 |
| 11     | 03/05 a 16/05/2027      | Publicação                  | Fase 3 |

## MVP (sprints 1 a 5)

Cada sprint termina com o app rodando em um celular real.

### Sprint 1: lista e cadastro

- [X] Configurar `JAVA_HOME` permanente no Windows
- [X] Montar o tema e a navegação com Navigation Compose
- [ ] Criar a tela de lista, com estado vazio
- [ ] Criar a tela de cadastro e edição, com coordenadas digitadas (RF01, RF02)
- [ ] Editar e excluir redes (RF03)

Pronto quando: uma rede cadastrada continua na lista após fechar o app.

### Sprint 2: localização

- [ ] Pedir a permissão de localização e tratar a recusa e a localização aproximada
- [ ] Preencher o local com o GPS atual (RF02)
- [ ] Mostrar a rede mais próxima e ordenar por distância (RF04, RF05)

Pronto quando: a ordem da lista muda conforme o celular se desloca.

### Sprint 3: direção e senhas

- [ ] Criar a tela de distância e seta em tempo real, usando GPS e sensores (RF06a)
- [ ] Adicionar o campo de senha oculto, com botão de copiar (RF13 a RF15)
- [ ] Rodar o teste instrumentado da criptografia no aparelho

Pronto quando: a seta aponta para a rede durante uma caminhada de teste.

### Sprint 4: exportar e importar

- [ ] Exportar a lista em JSON, com opção de excluir as senhas (RF07)
- [ ] Importar o JSON, tratando duplicadas e arquivo inválido
- [ ] Testar a ida e volta dos dados

Pronto quando: a lista exportada é restaurada em uma instalação limpa.

### Sprint 5: estabilização

- [ ] Testar em modo avião e em pelo menos duas versões do Android, incluindo a API 26
- [ ] Corrigir bugs e revisar textos, ícone e acessibilidade
- [ ] Usar o app no dia a dia por uma semana

Pronto quando: a versão 1.0 está instalada sem falhas conhecidas.

## Depois do MVP (sprints 6 a 9)

### Sprint 6: mapas e biometria

- [ ] Abrir o local em um app de mapas (RF06c)
- [ ] Proteger a exibição das senhas com biometria (RF17)

### Sprint 7: mapa offline

- [ ] Escolher a biblioteca e a fonte dos mapas, conferindo a licença de uso offline
- [ ] Mostrar as redes no mapa sem internet (RF06b)

### Sprint 8: conectar pelo app

- [ ] No Android 11 ou superior, pedir ao usuário para salvar a rede com `ACTION_WIFI_ADD_NETWORKS` (RF16) ([documentação](https://developer.android.com/develop/connectivity/wifi/wifi-save-network-passpoint-config))
- [ ] Definir o comportamento no Android 8 a 10

### Sprint 9: captura automática

- [ ] Fazer um protótipo para ver o que o Android permite ler da rede conectada
- [ ] Registrar a rede atual com o local, com consentimento do usuário
- [ ] Medir o consumo de bateria

## Publicação na Play Store (sprints 10 e 11)

Contas pessoais criadas após 13/11/2023 precisam de um teste fechado com 12 testadores por 14 dias seguidos ([Play Console](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)). Vale convidar os testadores já na sprint 5.

### Sprint 10: preparação e teste fechado

- [ ] Criar a conta de desenvolvedor
- [ ] Gerar o App Bundle assinado e guardar a chave em local seguro
- [ ] Escrever a política de privacidade, cobrindo localização e senhas
- [ ] Preparar a ficha da loja e a declaração de segurança dos dados
- [ ] Iniciar o teste fechado

### Sprint 11: publicação

- [ ] Corrigir o que os testadores apontarem
- [ ] Pedir o acesso à produção (a análise costuma levar até 7 dias)
- [ ] Publicar

Apps novos precisam ter como alvo a API 36 ou superior ([regra atual](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)). O projeto usa a 37 e atende à exigência.

## Riscos e decisões pendentes

| Tema                           | O que decidir ou acompanhar                                                                                          | Até quando           |
| ------------------------------ | -------------------------------------------------------------------------------------------------------------------- | --------------------- |
| Senhas no JSON                 | Texto puro ou protegidas por senha de exportação (a senha do Keystore não serve em outro aparelho)                | Sprint 4              |
| Redes já salvas no celular    | O app não deve contar com a leitura das redes e senhas salvas no Android; o cadastro é manual ou da rede conectada | Sprint 1              |
| Busca por endereço            | Decidir se entra no MVP; exige internet no cadastro                                                                  | Sprint 2              |
| Localização em segundo plano | Se a captura automática precisar dela, a revisão da Play Store fica mais exigente                                  | Sprint 9              |
| Testadores                     | Reunir pelo menos 12 pessoas com Android, de preferência mais                                                       | Sprint 10             |
| Prazo                          | Feriados de fim de ano e Carnaval podem atrasar as sprints 1, 2 e 5                                                  | Revisar a cada sprint |
