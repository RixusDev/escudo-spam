# Escudo Spam

[English](README.md) | **Português (BR)**

Bloqueador local e leve (~25 KB) de chamadas de telemarketing e spam para Android (API 29+), construído sobre a API oficial `CallScreeningService`, sem dependências externas e com foco total em privacidade.

<p align="center">
  <img src="docs/preview.png" alt="Escudo Spam v1.2 — Status, contadores e regras" width="280" />
  &nbsp;&nbsp;
  <img src="docs/preview-2.png" alt="Escudo Spam v1.2 — Listas, simulador e histórico de bloqueios" width="280" />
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

> **Testado em:** Samsung Galaxy S23 FE (Android 16 / One UI). Deve funcionar em qualquer aparelho com Android 10+ (API 29+), podendo variar conforme o filtro nativo e a gestão de bateria da fabricante.

### Como desinstalar

Desinstale normalmente pelas Configurações do Android (ou via `adb uninstall com.rixus.spamblocker`). O Android restaura automaticamente o app padrão anterior de Identificador de chamadas e spam e remove todos os dados locais.

## Privacidade e Segurança

- **Zero permissões solicitadas:** não pede acesso à internet (`INTERNET`), contatos (`READ_CONTACTS`) nem localização.
- **100% offline:** todas as regras e históricos ficam armazenados localmente em `SharedPreferences` com `MODE_PRIVATE`.
- **Hardened:** `android:allowBackup="false"` e `android:debuggable="false"`.
- **Serviço protegido:** `SpamCallScreeningService` exige `android.permission.BIND_SCREENING_SERVICE` (apenas o Android Telecom pode invocá-lo).

## Como funciona no Android (Observações importantes)

Para garantir que o **Escudo Spam** funcione corretamente e entender quando o contador/histórico registra uma chamada, vale lembrar como o próprio Android trata esse tipo de app:

- **Precisa estar como bloqueador padrão:** após instalar, abra o app e toque em **Ativar como Bloqueador Padrão** para que o Android passe a enviar as chamadas para o `SpamCallScreeningService`.
- **O bloqueio nativo do aparelho roda primeiro:** se o número já estiver bloqueado na lista nativa do app Telefone ou pelo filtro da fabricante (como Samsung Smart Call / Bloqueio Automático), o sistema rejeita a ligação *antes* de acionar o Escudo Spam — nesse caso ela não aparece no contador nem no histórico do app.
- **Contatos salvos nunca são enviados ao app:** por política de privacidade do próprio Android 10+, chamadas de números salvos na sua agenda nunca são repassadas para apps de `CallScreeningService` de terceiros. O Escudo Spam só analisa números fora dos seus contatos.
- **Otimização de bateria:** em aparelhos com economia agressiva em segundo plano (como Samsung One UI *Suspensão profunda*, Xiaomi, etc.), recomenda-se configurar **Configurações → Aplicativos → Escudo Spam → Bateria → Sem restrições** para garantir que o serviço responda dentro do limite de 5 segundos do Android.

## Recursos

- **Resumo de Proteção:** contador de chamadas bloqueadas no dia (reseta automaticamente à meia-noite), total acumulado e registro da última chamada analisada.
- **Prefixos de spam:** bloqueio configurável por prefixo (padrão seguro: `0303`, podendo adicionar faixas de centrais como `114000`, `113000`, etc.) com normalização automática de números brasileiros (`+55`, código de operadora `0XX`, etc.).
- **DDDs bloqueados:** bloqueio opcional por DDD.
- **Privados / ocultos:** opção para rejeitar chamadas sem identificação.
- **Lista Negra e Lista Branca:** a lista branca sempre tem prioridade.
- **Bloqueio silencioso:** rejeita sem tocar e sem notificação de chamada perdida (com opção de ocultar do registro do Telefone).
- **Simulador embutido:** teste qualquer número direto na tela do app para validar suas regras.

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
