# Escudo Spam

[English](README.md) | **Português (BR)**

Bloqueador local e leve (~25 KB) de chamadas de telemarketing e spam para Android (API 29+), construído sobre a API oficial `CallScreeningService`, sem dependências externas e com foco total em privacidade.

<p align="center">
  <img src="docs/preview.png" alt="Interface do Escudo Spam v1.2" width="320" />
</p>

## Transparência e Desenvolvimento

Este projeto foi criado com **ajuda de IA** para resolver um incômodo real do dia a dia (ligações diárias de telemarketing sem querer liberar acesso à agenda ou à internet para apps fechados de identificação de chamadas).

Por isso, o código foi mantido propositalmente **pequeno e fácil de auditar**:
- Apenas **4 arquivos Java puros** (`MainActivity`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamPrefs`)
- **Sem bibliotecas de terceiros**, sem dependências pesadas, sem analytics e sem rastreadores
- **0 permissões** no `AndroidManifest.xml` — o próprio sistema Android garante que o app não acessa rede nem contatos

Revisões de código, sugestões e pull requests são muito bem-vindos.

## Download (APK pronto)

Baixe o APK assinado diretamente na página de [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Baixe `escudo-spam.apk` na release mais recente (com hash SHA-256 nas notas da release).
2. Instale no celular Android (Android 10+ / API 29+).
3. Abra o **Escudo Spam** e toque em **Ativar como Bloqueador Padrão**.

## Privacidade e Segurança

- **Zero permissões solicitadas:** não pede acesso à internet (`INTERNET`), contatos (`READ_CONTACTS`) nem localização.
- **100% offline:** todas as regras e históricos ficam armazenados localmente em `SharedPreferences` com `MODE_PRIVATE`.
- **Hardened:** `android:allowBackup="false"` e `android:debuggable="false"`.
- **Serviço protegido:** `SpamCallScreeningService` exige `android.permission.BIND_SCREENING_SERVICE` (apenas o Android Telecom pode invocá-lo).

## Recursos

- **Resumo de Proteção:** contador de chamadas bloqueadas no dia (reseta automaticamente à meia-noite), total acumulado e registro da última chamada analisada.
- **Prefixos de spam:** bloqueio configurável por prefixo (padrão seguro: `0303`, podendo adicionar faixas de centrais como `114000`, `113000`, etc.) com normalização automática de números brasileiros (`+55`, código de operadora `0XX`, etc.).
- **DDDs bloqueados:** bloqueio opcional por DDD.
- **Privados / ocultos:** opção para rejeitar chamadas sem identificação.
- **Lista Negra e Lista Branca:** a lista branca sempre tem prioridade.
- **Bloqueio silencioso:** rejeita sem tocar e sem notificação de chamada perdida (com opção de ocultar do registro do Telefone).
- **Simulador embutido:** teste qualquer número direto na tela do app para validar suas regras.

## FAQ (Perguntas Frequentes)

### 1. Como testar minhas regras de bloqueio com segurança?
Use o cartão **Testar Número** diretamente no aplicativo. Digite qualquer número de telefone (ex.: `03031234567`) e toque em **Testar agora** para simular se ele seria bloqueado ou permitido com base nas suas regras atuais, sem precisar fazer ligações reais de teste.

### 2. O que acontece se um número estiver na lista branca e na lista negra?
**A lista branca sempre tem prioridade.** Se um número ou prefixo estiver cadastrado na sua lista branca, o Escudo Spam sempre permitirá a chamada, mesmo que ela corresponda a regras de bloqueio, DDDs bloqueados ou prefixos de spam.

### 3. Como desativar o Escudo Spam como bloqueador padrão ou desinstalá-lo?
- **Para alterar o app padrão:** Vá em **Configurações > Aplicativos > Aplicativos padrão > Aplicativo de identificação de chamadas e spam** (ou triagem de chamadas) no Android e selecione outro aplicativo ou Telefone.
- **Para desinstalar:** Você pode desinstalar o Escudo Spam normalmente pela tela inicial do dispositivo ou em **Configurações > Aplicativos > Escudo Spam > Desinstalar**. O Android restaurará automaticamente o triador de chamadas padrão do sistema.

## Como compilar do zero

O projeto compila diretamente com OpenJDK 17 e Android SDK (`platforms;android-35` e `build-tools;35.0.0`), sem precisar de Gradle:

```bash
JAVA_HOME=/caminho/para/jdk17 ANDROID_SDK_ROOT=/caminho/para/android-sdk ./build.sh
```

O script gera e assina o APK em `build/escudo-spam.apk` (criando uma keystore local `escudo-spam.keystore` ignorada pelo Git).

### Instalar via ADB

```bash
adb install -r build/escudo-spam.apk
```

## Licença

Distribuído sob a licença [MIT](LICENSE).
