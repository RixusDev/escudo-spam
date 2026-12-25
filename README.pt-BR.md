# Escudo Spam

[English](README.md) | **Português (BR)**

Bloqueador local e leve (~53 KB) de chamadas de telemarketing e spam para Android (API 29+), construído sobre a API oficial `CallScreeningService`, sem dependências externas e com foco total em privacidade.

<p align="center">
  <img src="docs/preview-pt-1.png" alt="Escudo Spam v1.4 — Aba Bloqueio" width="260" />
  &nbsp;&nbsp;
  <img src="docs/preview-pt-2.png" alt="Escudo Spam v1.4 — Aba Regras" width="260" />
</p>
<p align="center">
  <img src="docs/preview-pt-3.png" alt="Escudo Spam v1.4 — Aba Listas" width="260" />
  &nbsp;&nbsp;
  <img src="docs/preview-pt-4.png" alt="Escudo Spam v1.4 — Aba Testar" width="260" />
</p>

## Transparência e Desenvolvimento

Este projeto foi criado com **ajuda de IA** para resolver um incômodo real do dia a dia (ligações diárias de telemarketing sem querer liberar acesso à agenda ou à internet para apps fechados de identificação de chamadas).

Por isso, o código foi mantido propositalmente **pequeno e fácil de auditar**:
- Apenas **6 arquivos Java puros** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`)
- **Sem bibliotecas de terceiros**, sem dependências pesadas, sem analytics e sem rastreadores
- **0 permissões** no `AndroidManifest.xml` — o próprio sistema Android garante que o app não acessa rede nem contatos

Revisões de código, sugestões e pull requests são muito bem-vindos.

## Download (APK pronto)

<p align="center">
  <a href="https://apps.obtainium.imranr.dev/redirect.html?r=obtainium://add/https://github.com/RixusDev/escudo-spam">
    <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="48" />
  </a>
</p>

**Recomendado para atualizações automáticas:** instale o [Obtainium](https://github.com/ImranR98/Obtainium), toque no selo acima pelo celular (ou escolha **Adicionar app** no Obtainium e cole `https://github.com/RixusDev/escudo-spam`). O Obtainium acompanha as releases deste repositório e oferece cada novo APK assinado como atualização, então o Escudo Spam continua 100% offline e com 0 permissões.

Ou baixe manualmente:

Baixe o APK assinado diretamente na página de [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Baixe `escudo-spam.apk` na release mais recente (com hash SHA-256 nas notas da release).
2. Instale no celular Android (Android 10+ / API 29+).
3. Abra o **Escudo Spam** e toque em **Ativar como Bloqueador Padrão**.

> **Testado em:** Samsung Galaxy S23 FE (Android 16 / One UI). Deve funcionar em qualquer aparelho com Android 10+ (API 29+), podendo variar conforme o filtro nativo e a gestão de bateria da fabricante.
>
> **Idiomas e Regiões:** Interface automática em **Português (BR)** e **Inglês**, de acordo com o idioma do seu Android. Funciona com números **brasileiros e internacionais** — suporta prefixos/códigos de país globais (ex.: `0303`, `1800`, `44`), DDDs brasileiros de 2 dígitos (`+55`, operadora `0XX`), códigos de área de 3 dígitos dos EUA/Canadá (`+1 NXX...`) e lista negra/branca por correspondência exata ou sufixo. O prefixo `0303` vem pré-preenchido automaticamente no Brasil (`BR`) e vazio em outras regiões.

### Como atualizar

Como o **Escudo Spam** é 100% offline, ele não busca atualizações sozinho. Para atualizar sem perder suas regras, listas e contadores, baixe o novo `escudo-spam.apk` em [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest) e instale **por cima do app atual, sem desinstalar**. Se você adicionou o app pelo Obtainium (selo acima), ele oferece a atualização automaticamente e instala por cima do app atual, mantendo suas regras.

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
- **Contatos salvos não são enviados ao app:** nas versões atuais do Android, por política de privacidade do sistema, chamadas de números salvos na sua agenda não são repassadas para apps de `CallScreeningService` de terceiros. O Escudo Spam analisa apenas números fora dos seus contatos.
- **Otimização de bateria:** em aparelhos com economia agressiva em segundo plano (como Samsung One UI *Suspensão profunda*, Xiaomi, etc.), recomenda-se configurar **Configurações → Aplicativos → Escudo Spam → Bateria → Sem restrições** para garantir que o serviço responda dentro do limite de 5 segundos do Android.

## Recursos

- **Interface organizada em 4 abas:** abas dedicadas para **Bloqueio** (controle principal, contadores e resumo compacto do histórico que abre o histórico completo ao clicar), **Regras** (chips clicáveis com prefixos e DDDs recomendados + adição/remoção em 1 toque), **Listas** (Lista Negra e Lista Branca em chips interativos) e **Testar** (simulador separado com botões de teste rápido em 1 toque).
- **Resumo de Proteção:** contador de chamadas bloqueadas no dia (reseta automaticamente à meia-noite), total acumulado e registro da última chamada analisada.
- **Prefixos de spam:** bloqueio configurável para qualquer prefixo ou código de país (ex.: `0303`, `1800`, `44` ou faixas de centrais como `114000`), com normalização automática de números brasileiros (`+55`, operadora `0XX`) e norte-americanos (`+1`).
- **DDDs / Códigos de área bloqueados:** suporta tanto **DDDs brasileiros de 2 dígitos** (ex.: `11`, `21`) quanto **códigos de área de 3 dígitos dos EUA/Canadá** (ex.: `415`, `800`).
- **Bloquear tudo fora dos contatos (opcional, 0 permissões):** bloqueia qualquer número desconhecido sem pedir `READ_CONTACTS` — nas versões atuais do Android, contatos salvos não são enviados para apps de `CallScreeningService` de terceiros, então sua agenda continua tocando normalmente.
- **Permitir chamada repetida (opcional, 3 min):** quando o bloqueio de desconhecidos está ativo, deixa passar a 2ª ligação do mesmo número em até 3 minutos para entregas ou emergências (números na Lista Negra continuam bloqueados).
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
KEYSTORE_PASS="escolha-uma-senha" JAVA_HOME=/caminho/para/jdk17 ANDROID_SDK_ROOT=/caminho/para/android-sdk ./build.sh
```

Para rodar os testes unitários (sem precisar do Android SDK):

```bash
javac --release 11 -d build/test-classes src/com/rixus/spamblocker/SpamRulesEngine.java tests/SpamRulesEngineTest.java
java -cp build/test-classes com.rixus.spamblocker.SpamRulesEngineTest
```

O script gera e assina o APK em `build/escudo-spam.apk` (criando uma keystore local `escudo-spam.keystore` ignorada pelo Git).

> **Aviso sobre a chave de assinatura:** Se você compilar do código-fonte gerando sua própria keystore local, o Android não permitirá instalar esse APK por cima do APK oficial da Release porque a assinatura é diferente. Nesse caso, é preciso desinstalar o app antes (o que apaga as regras e o histórico salvos).

### Instalar via ADB

```bash
adb install -r build/escudo-spam.apk
```

## Licença

Distribuído sob a licença [MIT](LICENSE).
