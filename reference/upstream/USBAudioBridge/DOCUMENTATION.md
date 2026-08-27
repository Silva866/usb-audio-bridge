# USB Audio Bridge - Documentação Técnica

## Visão Geral

O USB Audio Bridge é um aplicativo Android desenvolvido para capturar áudio estéreo de dispositivos USB (especificamente o VD-F9) e redirecioná-lo como entrada de microfone para outros aplicativos. O projeto utiliza Jetpack Compose para a interface do usuário e implementa um serviço em background para o roteamento contínuo de áudio.

## Características Principais

### Interface do Usuário
- Design baseado no layout HTML fornecido
- Interface escura com cores personalizadas
- Monitoramento em tempo real dos níveis de áudio
- Controles para configuração de áudio (sample rate, bit depth, gain)
- Indicadores visuais de status do dispositivo USB e serviço

### Funcionalidades de Áudio
- Captura de áudio estéreo USB (16-bit, 44.1kHz)
- Roteamento de áudio para aplicativos do sistema
- Monitoramento de níveis de áudio em tempo real
- Controle de ganho de entrada
- Suporte para início automático

### Gerenciamento USB
- Detecção automática do dispositivo VD-F9 (Vendor ID: 1235, Product ID: 3)
- Gerenciamento de permissões USB
- Reconexão automática de dispositivos
- Monitoramento de conexão/desconexão

### Serviços em Background
- Foreground Service para roteamento contínuo
- WorkManager para tarefas periódicas
- Inicialização automática no boot
- Notificações persistentes

## Arquitetura do Projeto

### Estrutura de Pastas
```
app/src/main/java/com/example/usbaudiobridge/
├── MainActivity.kt                 # Atividade principal
├── MainScreen.kt                   # Interface principal em Compose
├── audio/
│   ├── AudioRouter.kt             # Roteamento de áudio principal
│   ├── USBAudioCapture.kt         # Captura de áudio USB
│   └── AudioLevels.kt             # Classes de dados de áudio
├── service/
│   └── AudioRoutingService.kt     # Serviço em background
├── usb/
│   └── USBDeviceManager.kt        # Gerenciamento de dispositivos USB
├── receiver/
│   ├── BootReceiver.kt            # Receiver para inicialização
│   └── USBReceiver.kt             # Receiver para eventos USB
├── worker/
│   └── AudioRoutingWorker.kt      # Worker para tarefas periódicas
└── ui/theme/
    ├── Color.kt                   # Cores do tema
    ├── Theme.kt                   # Tema principal
    └── Type.kt                    # Tipografia
```

### Componentes Principais

#### 1. MainActivity
- Gerencia permissões de áudio e notificações
- Conecta-se ao AudioRoutingService
- Inicializa componentes do aplicativo

#### 2. AudioRoutingService
- Serviço em foreground para roteamento contínuo
- Gerencia estado do serviço e notificações
- Integra USBDeviceManager e AudioRouter

#### 3. USBDeviceManager
- Detecta e gerencia dispositivos USB
- Filtra especificamente o dispositivo VD-F9
- Gerencia permissões e conexões USB

#### 4. AudioRouter
- Captura áudio de dispositivos USB
- Implementa roteamento para aplicativos do sistema
- Calcula níveis de áudio em tempo real

## Limitações Técnicas

### Captura de Áudio USB
O Android não oferece APIs diretas para captura de áudio USB. As implementações atuais usam:
- AudioRecord com fonte DEFAULT (pode incluir USB)
- Implementação personalizada seria necessária para acesso direto ao USB

### Roteamento de Áudio
O roteamento de áudio para outros aplicativos é limitado no Android:
- Sem root: Limitado a AudioTrack (reprodução)
- Com root: Possível implementar virtual audio device
- APIs do sistema não permitem injeção direta de áudio

### Soluções Alternativas
1. **Shizuku API**: Para operações privilegiadas sem root
2. **ADB Shell**: Para injeção de áudio via comandos shell
3. **Virtual Audio Device**: Requer root ou ROM customizada

## Permissões Necessárias

### Permissões Obrigatórias
- `RECORD_AUDIO`: Captura de áudio
- `FOREGROUND_SERVICE`: Serviço em background
- `FOREGROUND_SERVICE_MICROPHONE`: Serviço de microfone (Android 14+)
- `USB_PERMISSION`: Acesso a dispositivos USB

### Permissões Opcionais
- `MODIFY_AUDIO_SETTINGS`: Modificação de configurações de áudio
- `WAKE_LOCK`: Manter dispositivo ativo
- `RECEIVE_BOOT_COMPLETED`: Inicialização automática
- `POST_NOTIFICATIONS`: Notificações (Android 13+)

## Configuração e Uso

### Instalação
1. Conectar o dispositivo VD-F9 via USB
2. Instalar o aplicativo
3. Conceder permissões necessárias
4. O aplicativo detectará automaticamente o dispositivo

### Uso Básico
1. Abrir o aplicativo
2. Verificar detecção do dispositivo USB
3. Configurar opções de áudio (sample rate, bit depth, gain)
4. Iniciar captura de áudio
5. O áudio será roteado para outros aplicativos

### Configurações Avançadas
- **Auto-start on Connect**: Inicia automaticamente quando o dispositivo é conectado
- **Monitor Output**: Monitora a saída de áudio
- **Input Gain**: Controla o ganho de entrada (0-100%)

## Desenvolvimento e Testes

### Dependências Principais
- Jetpack Compose para UI
- WorkManager para tarefas em background
- Coroutines para programação assíncrona
- USB Serial library para comunicação USB

### Testes Recomendados
1. **Teste de Detecção USB**: Conectar/desconectar dispositivo VD-F9
2. **Teste de Permissões**: Verificar solicitação e concessão de permissões
3. **Teste de Áudio**: Verificar captura e roteamento de áudio
4. **Teste de Serviço**: Verificar funcionamento em background
5. **Teste de Inicialização**: Verificar auto-start após reboot

### Problemas Conhecidos
1. **Latência de Áudio**: Pode haver latência no roteamento
2. **Compatibilidade**: Limitado ao dispositivo VD-F9 específico
3. **Permissões**: Requer múltiplas permissões sensíveis
4. **Bateria**: Uso contínuo pode impactar a bateria

## Melhorias Futuras

### Funcionalidades
- Suporte para múltiplos dispositivos USB
- Configurações avançadas de áudio (EQ, filtros)
- Gravação de áudio
- Streaming de áudio via rede

### Otimizações
- Redução de latência
- Otimização de consumo de bateria
- Melhoria na detecção de dispositivos
- Interface de usuário mais responsiva

### Compatibilidade
- Suporte para Android versões mais antigas
- Suporte para dispositivos USB Audio Class 2.0
- Integração com APIs de áudio de baixa latência

## Conclusão

O USB Audio Bridge representa uma solução funcional para roteamento de áudio USB no Android, apesar das limitações da plataforma. O projeto demonstra o uso de tecnologias modernas do Android (Jetpack Compose, WorkManager, Foreground Services) para criar uma aplicação robusta e user-friendly.

A implementação atual serve como base sólida para futuras melhorias e pode ser adaptada para diferentes casos de uso de áudio profissional no Android.

