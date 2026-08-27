# USB Audio Bridge

O **USB Audio Bridge** é um aplicativo móvel open source para Android que organiza o fluxo de uso de interfaces de áudio USB, com foco inicial no dispositivo **VD-F9**. A interface oferece consulta do dispositivo, preferências persistentes de formato e ganho, controle de monitoramento local e um caminho de integração para código Android nativo.

> **Escopo honesto:** a interface e o monitoramento local estão implementados no app. A comunicação direta com USB Host e a injeção de áudio em outros aplicativos Android precisam de um módulo Android nativo, pois não estão disponíveis na pré-visualização web nem no Expo Go. O código original fornecido é preservado como referência de integração.

## O que está incluído

| Área | Implementação atual |
|---|---|
| Interface móvel | Telas **Bridge**, **Rotas** e **Ajustes**, otimizadas para uso em retrato e uma mão. |
| Configuração local | Taxa de amostragem, profundidade, canais, ganho, auto-início, monitor e tela ativa persistidos com AsyncStorage. |
| Monitoramento | Solicita a permissão de microfone somente ao iniciar e registra a entrada padrão disponibilizada pelo Android. |
| Consulta USB | Camada tipada que consulta um módulo Android chamado `UsbAudioBridge` quando a build o incluir; mostra um estado claro quando ele não existe. |
| Referência nativa | Fontes Kotlin recebidos em `reference/upstream/USBAudioBridge/`, incluindo o gerenciador `UsbManager`, o serviço de roteamento e o filtro do VD-F9. |
| Distribuição | Perfil `preview` em `eas.json` configurado para gerar um arquivo instalável `.apk`. |

## Requisitos

Para usar USB Host, o aparelho Android precisa suportar o modo host, enumerar o dispositivo conectado e conceder a permissão de acesso. A documentação Android orienta declarar `android.hardware.usb.host`, identificar o dispositivo por filtro ou enumeração e solicitar permissão antes da comunicação. [1]

O perfil original do VD-F9 usa os identificadores **Vendor ID 1235** e **Product ID 3**, áudio estéreo a **44,1 kHz/16-bit**. Esses valores são pontos de partida; a disponibilidade real do dispositivo e do formato depende do firmware e do sistema Android.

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

O APK da primeira release pública pode ser baixado diretamente em [USB Audio Bridge v1.0.0](https://github.com/Silva866/usb-audio-bridge/releases/download/v1.0.0/usb-audio-bridge-v1.0.0.apk). O checksum SHA-256 publicado para esse arquivo é `acac50a8908835328abe14fbd9f2402895f8280b472d487c6503aa8616f8160b`.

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

A camada JavaScript está preparada para consumir o método `NativeModules.UsbAudioBridge.getUsbAudioDevice()`. A implementação desse módulo deve:

1. Enumerar dispositivos com `UsbManager` e verificar os IDs do VD-F9.
2. Solicitar a permissão USB com um `PendingIntent` quando necessário.
3. Inspecionar interfaces e endpoints de áudio antes de abrir a conexão.
4. Encerrar a interface e a conexão ao remover o cabo.
5. Expor ao JavaScript somente o estado necessário: disponibilidade, nome, fabricante, detalhe e permissão.

O Android recomenda realizar transferências USB fora da thread de interface e fechar a conexão ao final da sessão. [1] Os arquivos recebidos em `reference/upstream/USBAudioBridge/app/src/main/java/` demonstram esses pontos, mas requerem auditoria e integração como módulo nativo antes de entrarem em uma build de produção.

O `expo-audio` é apropriado para reprodução e gravação locais; cenários de processamento e comunicação em tempo real exigem uma camada mais avançada. [3] Além disso, o próprio projeto original reconhece que transformar a entrada USB em microfone virtual para outros aplicativos não é uma capacidade padrão do Android. Por isso, o aplicativo não promete essa função sem o módulo nativo e validação por dispositivo.

## Estrutura

| Caminho | Finalidade |
|---|---|
| `app/(tabs)/` | Telas móveis Bridge, Rotas e Ajustes. |
| `lib/bridge/` | Modelos, persistência local, provedor de sessão e adaptador de módulo USB. |
| `tests/bridge.storage.test.ts` | Testes de normalização das preferências de áudio. |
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
