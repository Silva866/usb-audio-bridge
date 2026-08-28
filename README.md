# USB Audio Bridge

O **USB Audio Bridge** é um aplicativo móvel open source para Android que detecta interfaces compatíveis com **USB Audio Class**, permite selecionar uma entrada USB e uma saída física, e mantém uma ponte PCM estéreo ativa com uma notificação persistente. A versão atual é **0.0.2**.

> **Escopo honesto:** a versão 0.0.2 inclui um módulo Kotlin integrado à build Android para enumerar dispositivos físicos e executar a ponte em serviço de primeiro plano. Um APK comum não consegue transformar essa entrada em microfone virtual nem injetar áudio em aplicativos arbitrários; o Android pode silenciar uma captura concorrente. [6]

## O que está incluído

| Área | Implementação atual |
|---|---|
| Interface móvel | Telas **Bridge**, **Rotas** e **Ajustes**, otimizadas para uso em retrato e uma mão. |
| Configuração local | Taxa de amostragem, ganho, início assistido, tela ativa e IDs da entrada/saída física persistidos com AsyncStorage. |
| Ponte estéreo | O serviço Android copia PCM 16-bit estéreo da entrada USB para a saída física selecionada e encerra a sessão ao perder o dispositivo ativo. |
| Consulta USB | O módulo `UsbAudioBridge` usa `AudioManager.getDevices()` para listar interfaces USB, fones, Bluetooth, alto-falante e demais endpoints físicos disponíveis. |
| Execução contínua | O serviço Android de primeiro plano exibe uma notificação persistente enquanto a ponte estiver ativa. [7] |
| Referência nativa | Fontes Kotlin recebidos em `reference/upstream/USBAudioBridge/`, mantidos como referência técnica e sujeitos à licença original. |
| Distribuição | Perfil `preview` em `eas.json` configurado para gerar um arquivo instalável `.apk`. |

## Requisitos

Para usar USB Host, o aparelho Android precisa suportar o modo host e reconhecer a interface conectada. A versão 0.0.2 enumera endpoints de áudio por `AudioDeviceInfo` e filtra os tipos USB, incluindo `TYPE_USB_DEVICE`, `TYPE_USB_HEADSET` e `TYPE_USB_ACCESSORY`; a disponibilidade de taxas, canais e formatos depende do que o aparelho reportar. [6]

O perfil original do VD-F9 usa os identificadores **Vendor ID 1235** e **Product ID 3**, áudio estéreo a **44,1 kHz/16-bit**, mas deixou de ser um filtro da aplicação. A ponte negocia 48 kHz ou 44,1 kHz e exige suporte estéreo nos endpoints selecionados.

## Executar o projeto

Instale as dependências e inicie o Expo:

```bash
pnpm install
pnpm dev
```

Para validar o código antes de criar uma build, use:

```bash
pnpm test
pnpm check
```

## Gerar o APK

O perfil `preview` já define `android.buildType` como `apk`. Em um clone do projeto com a conta Expo configurada, use:

```bash
npx eas build --platform android --profile preview
```

O EAS Build gera AAB por padrão; para instalar diretamente em um aparelho Android é necessário solicitar um perfil que produza APK, exatamente como o perfil `preview` deste projeto. [2]

No ambiente gerenciado em que este projeto foi criado, salve um checkpoint e use o botão **Publish** da interface para iniciar a compilação Android e obter o APK. Não tente compilar manualmente o APK dentro do sandbox.

O APK da primeira release pública pode ser baixado diretamente em [USB Audio Bridge v1.0.0](https://github.com/Silva866/usb-audio-bridge/releases/download/v1.0.0/usb-audio-bridge-v1.0.0.apk). A versão atual, [USB Audio Bridge v0.0.2](https://github.com/Silva866/usb-audio-bridge/releases/download/v0.0.2/usb-audio-bridge-v0.0.2.apk), inclui suporte a USB Audio Class universal e roteamento entre endpoints físicos. O checksum SHA-256 do APK 0.0.2 é `139d1461c38121aa2c87dd217b03ad3f549d909a3ded73dcd62be39e4e2570c4`.

### Autenticação Expo/EAS

Para usar o botão **Publish**, não é necessário inserir uma chave de API no código do aplicativo. Será preciso apenas entrar em uma conta Expo quando a plataforma solicitar. Para acionar builds pela linha de comando ou por CI/CD, crie um **Personal Access Token** no [painel de tokens do Expo](https://expo.dev/settings/access-tokens), dê a ele um nome identificável e guarde o valor como uma senha. Em seguida, armazene-o exclusivamente como segredo com o nome `EXPO_TOKEN`; a documentação do Expo informa que esse token autentica comandos EAS e pode ser revogado no mesmo painel. [4]

| Cenário | Credencial necessária | Onde configurar |
|---|---|---|
| Publicação pela interface do projeto | Nenhuma chave no código | Autenticação interativa na conta Expo, quando solicitada. |
| Build EAS por terminal pessoal | `EXPO_TOKEN` opcional | Variável de ambiente local; alternativamente, use `eas login`. |
| Build automatizada por CI/CD | `EXPO_TOKEN` | Cofre de segredos do provedor de CI, nunca no repositório. |

Após criar um token, não o copie para arquivos como `.env` versionado, `app.config.ts` ou `eas.json`. Caso ele seja exposto, revogue-o imediatamente no painel Expo e crie outro. [4]

### Build automático a cada atualização

O arquivo `.eas/workflows/build-apk.yml` cria um APK de distribuição interna sempre que houver um envio de código à branch `main`. Alterações exclusivamente em arquivos Markdown são ignoradas para não consumir builds com documentação. Quando uma atualização mais recente chegar durante uma compilação em andamento, a compilação anterior da mesma branch será cancelada.

Para ativar o gatilho, conecte uma única vez o repositório GitHub ao projeto Expo: abra as [configurações GitHub do projeto Expo](https://expo.dev/accounts/[account]/projects/[projectName]/github), instale o aplicativo GitHub do Expo, selecione o repositório que contém este projeto e confirme a conexão. O Expo passa então a observar os envios à branch `main` e executa o workflow configurado. [5]

O token `EXPO_TOKEN` foi validado de forma segura para uso em automações de linha de comando. O workflow EAS hospedado não escreve esse token no repositório; mantenha-o somente no cofre de segredos se futuramente criar automação por outro provedor de CI/CD.

## Integração USB Android nativa

O módulo local `modules/usb-audio-bridge/` é autovinculado pela build Expo e fornece quatro operações: listar endpoints físicos, consultar o estado da ponte, iniciar a cópia PCM e encerrar a sessão. O serviço inicia somente após a pessoa iniciar a sessão e conceder `RECORD_AUDIO`; ele usa o tipo de serviço `microphone`, que é apropriado para captura contínua em segundo plano. [7]

O Android não fornece uma API pública que faça todos os aplicativos escolhidos receberem essa entrada USB. Duas aplicações comuns não têm garantia de captura simultânea e uma pode receber silêncio, conforme a política de prioridade do sistema. Por isso, a tela **Rotas** mostra exclusivamente entradas USB e saídas físicas — como fones, interface USB, Bluetooth e alto-falante. [6]

## Estrutura

| Caminho | Finalidade |
|---|---|
| `app/(tabs)/` | Telas móveis Bridge, Rotas e Ajustes. |
| `lib/bridge/` | Modelos, persistência local, provedor de sessão e adaptador de módulo USB. |
| `modules/usb-audio-bridge/` | Módulo Expo Android local, serviço de primeiro plano e loop PCM estéreo. |
| `tests/bridge.storage.test.ts` | Testes de normalização das preferências de áudio e IDs físicos. |
| `tests/bridge.routing.test.ts` | Testes de filtragem de endpoints USB e montagem da rota estéreo. |
| `reference/upstream/` | Código Kotlin recebido, mantido somente como referência técnica. |
| `design.md` | Decisões de interface e fluxos de uso. |
| `eas.json` | Perfil de build do APK. |

## Licença e contribuição

O código do aplicativo Expo/React Native é disponibilizado sob a licença MIT. Consulte também [`NOTICE.md`](NOTICE.md): os fontes Kotlin recebidos não traziam uma licença explícita e não devem ser redistribuídos como MIT sem autorização do titular.

Contribuições são bem-vindas por meio de branches pequenas, testes de lógica e descrição clara do aparelho Android e da interface USB usada na validação.

## Referências

[1] [Android Developers — USB host overview](https://developer.android.com/develop/connectivity/usb/host)

[2] [Expo — Build APKs for Android Emulators and devices](https://docs.expo.dev/build-reference/apk/)

[3] [Expo — Audio](https://docs.expo.dev/versions/latest/sdk/audio/)

[4] [Expo — Programmatic access](https://docs.expo.dev/accounts/programmatic-access/)

[5] [Expo — Get started with EAS Workflows](https://docs.expo.dev/eas/workflows/get-started/)

[6] [Android Developers — AudioDeviceInfo](https://developer.android.com/reference/android/media/AudioDeviceInfo) e [Sharing audio input](https://developer.android.com/media/platform/sharing-audio-input)

[7] [Android Developers — Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)
