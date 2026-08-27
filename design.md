# Plano de Interface — USB Audio Bridge

O **USB Audio Bridge** será um controlador local para o roteamento de áudio por USB em dispositivos Android. A experiência é pensada para orientação retrato (9:16), uso com uma mão e resposta clara ao estado do hardware. A aplicação não exige conta, sincronização em nuvem ou coleta de dados.

## Direção visual

O produto usará uma linguagem técnica e sóbria, inspirada em equipamentos de áudio profissionais. O fundo grafite reduz fadiga visual em sessões longas; azul-ciano identifica a rota ativa; verde indica sinal e funcionamento normal; âmbar indica atenção. Cartões de grande contraste concentram os controles principais acima da dobra.

| Elemento | Cor | Uso |
|---|---:|---|
| Grafite profundo | `#0B1020` | Fundo principal e tela inativa |
| Painel | `#141C2E` | Cartões e controles agrupados |
| Azul-ciano | `#32C5FF` | Ação principal, rota selecionada e foco |
| Verde-sinal | `#42D392` | Conexão e roteamento em execução |
| Âmbar | `#F5B942` | Avisos e estados que pedem atenção |
| Texto principal | `#F4F7FB` | Títulos, métricas e comandos |

## Lista de telas

| Tela | Conteúdo principal | Funções |
|---|---|---|
| **Bridge** | Estado da conexão USB, equipamento detectado, nível de sinal e ação principal | Iniciar/parar a ponte, solicitar permissão USB, atualizar o estado e controlar ganho/mudo |
| **Rotas** | Origem, destino, formato e estado de cada rota local | Selecionar rota, ativar/desativar, ajustar ganho e aplicar uma configuração salva |
| **Ajustes** | Taxa de amostragem, canais, inicialização automática, tela ativa e informações de privacidade | Persistir preferências locais e exibir as limitações/etapas de integração nativa |

## Fluxos essenciais

O fluxo primário inicia quando a pessoa conecta uma interface de áudio USB e abre **Bridge**. O aplicativo consulta a integração nativa; caso não haja um dispositivo ou a permissão ainda não tenha sido concedida, apresenta uma orientação inequívoca. Ao tocar em **Iniciar ponte**, o aplicativo valida o dispositivo e a rota escolhida, ativa o estado de operação, mantém a tela ligada durante a sessão e apresenta o comando de parada na mesma posição.

No fluxo de configuração, a pessoa abre **Rotas**, seleciona uma origem e um destino compatíveis e ajusta o ganho. A seleção fica gravada apenas no dispositivo. Em **Ajustes**, a pessoa escolhe preferências de áudio e comportamento ao conectar um cabo, que serão aplicadas na próxima sessão.

## Modelo de dados local

As preferências serão persistidas localmente com AsyncStorage. A camada de integração USB usará uma interface tipada para permitir que o aplicativo apresente informações reais quando a implementação nativa Android estiver disponível, além de um estado seguro e explicativo em ambientes de pré-visualização ou Expo Go.

| Modelo | Campos principais |
|---|---|
| `BridgeSettings` | taxa de amostragem, canais, ganho, auto-início, manter tela ativa |
| `UsbAudioDevice` | identificador, nome, fabricante, produto, conexão, permissão |
| `AudioRoute` | id, origem, destino, ativo, ganho, taxa de amostragem |
| `BridgeStatus` | fase, título, detalhe, nível de sinal, duração da sessão |

## Critério de conclusão

O aplicativo deverá apresentar uma experiência navegável e acessível, gravar preferências sem rede, sinalizar claramente o estado do USB e ficar preparado para a geração Android. A comunicação direta USB-áudio será delegada ao módulo Android nativo incluído no projeto de origem; a configuração de compilação documentará como embuti-lo na build APK de desenvolvimento.
