# USB Audio Bridge

Um aplicativo Android profissional para roteamento de áudio USB estéreo, especificamente projetado para o dispositivo VD-F9.

## 🎯 Objetivo

Capturar áudio estéreo de dispositivos USB (VD-F9) e redirecioná-lo como entrada de microfone estéreo para outros aplicativos Android.

## ✨ Características

- **Interface Moderna**: Design baseado em Jetpack Compose com tema escuro profissional
- **Roteamento de Áudio**: Captura e redireciona áudio USB em tempo real
- **Monitoramento Visual**: Níveis de áudio estéreo (L/R) em tempo real
- **Detecção Automática**: Reconhece automaticamente o dispositivo VD-F9
- **Serviço em Background**: Funcionamento contínuo mesmo com app em background
- **Auto-start**: Inicia automaticamente quando o dispositivo é conectado

## 🔧 Especificações Técnicas

### Dispositivo Suportado
- **Nome**: VD-F9 Audio Interface
- **Vendor ID**: 1235
- **Product ID**: 3
- **Classe**: USB Audio Class 1.0
- **Formato**: 16-bit estéreo, 44.1kHz

### Requisitos do Sistema
- Android 7.0 (API 24) ou superior
- Suporte a USB Host
- Permissões de áudio e USB

## 🚀 Instalação e Uso

### Pré-requisitos
1. Dispositivo Android com suporte USB Host
2. Cabo USB OTG (se necessário)
3. Interface de áudio VD-F9

### Passos de Instalação
1. Instalar o APK no dispositivo Android
2. Conectar o dispositivo VD-F9 via USB
3. Conceder as permissões solicitadas
4. O aplicativo detectará automaticamente o dispositivo

### Como Usar
1. **Conectar Dispositivo**: Conecte o VD-F9 via USB
2. **Verificar Detecção**: O status mudará para "VD-F9 ready for audio"
3. **Configurar Áudio**: Ajuste sample rate, bit depth e gain conforme necessário
4. **Iniciar Captura**: Pressione "Start Capture" para começar o roteamento
5. **Monitorar Níveis**: Observe os medidores de nível L/R em tempo real

## 📱 Interface do Usuário

### Seções Principais

#### Header
- Status do serviço em background
- Indicador visual de estado (ativo/parado/erro)

#### USB Device
- Status de conexão do dispositivo VD-F9
- Botão para buscar dispositivos
- Indicadores visuais de estado da conexão

#### Audio Stream
- Visualização em tempo real do sinal de áudio
- Medidores de nível estéreo (L/R)
- Status da qualidade de áudio (44.1kHz/16bit)

#### Capture Control
- Botão Start/Stop para controle de captura
- Opções de auto-start e monitor output
- Controles de configuração

#### Audio Settings
- Sample Rate (44.1 kHz)
- Bit Depth (16-bit)
- Input Gain (0-100%)

## 🔒 Permissões Necessárias

- **RECORD_AUDIO**: Para captura de áudio
- **FOREGROUND_SERVICE**: Para serviço em background
- **USB_PERMISSION**: Para acesso ao dispositivo USB
- **MODIFY_AUDIO_SETTINGS**: Para configurações de áudio
- **POST_NOTIFICATIONS**: Para notificações (Android 13+)

## ⚙️ Arquitetura

### Componentes Principais
- **MainActivity**: Interface principal e gerenciamento de permissões
- **AudioRoutingService**: Serviço em background para roteamento contínuo
- **USBDeviceManager**: Gerenciamento de dispositivos USB
- **AudioRouter**: Captura e roteamento de áudio
- **WorkManager**: Tarefas periódicas e monitoramento

### Tecnologias Utilizadas
- **Jetpack Compose**: Interface do usuário moderna
- **Kotlin Coroutines**: Programação assíncrona
- **WorkManager**: Tarefas em background
- **USB Host API**: Comunicação com dispositivos USB
- **Audio API**: Captura e reprodução de áudio

## 🚧 Limitações Conhecidas

### Limitações do Android
- **Captura USB Direta**: Android não oferece APIs diretas para captura de áudio USB
- **Roteamento de Áudio**: Limitações para injeção de áudio em outros apps sem root
- **Latência**: Pode haver latência no roteamento de áudio

### Soluções Implementadas
- Uso de AudioRecord com fonte DEFAULT
- Roteamento via AudioTrack para reprodução
- Implementação de virtual audio source

## 🔮 Melhorias Futuras

### Funcionalidades Planejadas
- Suporte para múltiplos dispositivos USB
- Configurações avançadas de áudio (EQ, filtros)
- Gravação de sessões de áudio
- Streaming de áudio via rede

### Otimizações
- Redução de latência de áudio
- Otimização de consumo de bateria
- Melhoria na detecção de dispositivos
- Interface mais responsiva

## 📄 Licença

Este projeto é desenvolvido para fins educacionais e de demonstração. Consulte a documentação técnica para mais detalhes sobre implementação.

## 🤝 Contribuição

Para contribuir com o projeto:
1. Faça um fork do repositório
2. Crie uma branch para sua feature
3. Implemente as mudanças
4. Teste thoroughly
5. Submeta um pull request

## 📞 Suporte

Para suporte técnico ou dúvidas sobre o projeto, consulte a documentação técnica completa em `DOCUMENTATION.md`.

---

**Nota**: Este aplicativo foi desenvolvido especificamente para o dispositivo VD-F9 e pode requerer adaptações para outros dispositivos USB de áudio.

