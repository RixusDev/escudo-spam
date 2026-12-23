# Escudo Spam

Bloqueador local e leve de chamadas de telemarketing e spam para Android (API 29+), construído sobre a API oficial `CallScreeningService`, sem dependências externas e com foco em privacidade.

## Privacidade e Segurança

- **Zero permissões solicitadas:** não pede acesso à internet (`INTERNET`), contatos (`READ_CONTACTS`) nem localização.
- **100% offline:** todas as regras e históricos ficam armazenados localmente em `SharedPreferences` com `MODE_PRIVATE`.
- **Hardened:** `android:allowBackup="false"` e `android:debuggable="false"`.
- **Serviço protegido:** `SpamCallScreeningService` exige `android.permission.BIND_SCREENING_SERVICE` (apenas o Android Telecom pode invocá-lo).

## Recursos

- **Resumo de Proteção:** contador de chamadas bloqueadas no dia (reseta automaticamente à meia-noite), total acumulado e registro da última chamada analisada.
- **Prefixos de spam:** bloqueio configurável por prefixo (padrão seguro: `0303`, podendo adicionar faixas de centrais como `282102`, `314146`, etc.) com normalização automática de números brasileiros (`+55`, operadora `0XX`, etc.).
- **DDDs bloqueados:** bloqueio opcional por DDD.
- **Privados / ocultos:** opção para rejeitar chamadas sem identificação.
- **Lista Negra e Lista Branca:** lista branca sempre tem prioridade.
- **Bloqueio silencioso:** rejeita sem tocar e sem notificação de chamada perdida (com opção de ocultar do registro do Telefone).
- **Simulador embutido:** teste qualquer número direto na tela do app para validar suas regras.

## Como compilar

O projeto compila diretamente com OpenJDK 17 e Android SDK (`platforms;android-35` e `build-tools;35.0.0`), sem precisar de Gradle:

```bash
JAVA_HOME=/caminho/para/jdk17 ANDROID_SDK_ROOT=/caminho/para/android-sdk ./build.sh
```

O script gera e assina o APK em `build/escudo-spam.apk` (criando uma keystore local `escudo-spam.keystore` ignorada pelo Git).

### Instalar via ADB

```bash
adb install -r build/escudo-spam.apk
```

Depois, abra o **Escudo Spam** no celular e toque em **Ativar como Bloqueador Padrão**.
