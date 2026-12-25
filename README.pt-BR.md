# Escudo Spam

[🇺🇸 English](README.md) | **🇧🇷 Português (BR)** | [🇪🇸 Español](README.es.md)

Bloqueador local e leve (~77 KB) de chamadas de telemarketing e spam para Android (API 29+), construído sobre a API oficial `CallScreeningService`, sem dependências externas e com **0 permissões solicitadas**.

---

## Capturas de Tela (v1.5)

| Bloqueio e Resumo (7 dias) | Regras, Simulador e Backup |
| :---: | :---: |
| <img src="docs/preview-pt-1.png" alt="Escudo Spam v1.5 — Aba Bloqueio" width="260" /> | <img src="docs/preview-pt-2.png" alt="Escudo Spam v1.5 — Aba Regras" width="260" /> |

| Listas e Números Bloqueados | Config, Tema e Idiomas |
| :---: | :---: |
| <img src="docs/preview-pt-3.png" alt="Escudo Spam v1.5 — Aba Listas" width="260" /> | <img src="docs/preview-pt-4.png" alt="Escudo Spam v1.5 — Aba Config" width="260" /> |

---

## Transparência e Desenvolvimento

Este projeto foi criado com **ajuda de IA** para resolver um incômodo real do dia a dia (ligações diárias de telemarketing sem querer liberar acesso à agenda ou à internet para apps fechados de identificação de chamadas).

Por isso, o código foi mantido propositalmente **pequeno e fácil de auditar**:
- Apenas **6 arquivos Java puros** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`)
- **Sem bibliotecas de terceiros**, sem dependências pesadas, sem analytics e sem rastreadores
- **0 permissões** no `AndroidManifest.xml` — o próprio sistema Android garante que o app não acessa rede nem contatos

Revisões de código, sugestões e pull requests são muito bem-vindos.

## Download (APK pronto)

Baixe o APK assinado diretamente na página de [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Baixe `escudo-spam.apk` na release mais recente (com hash SHA-256 nas notas da release).
2. Instale no celular Android (Android 10+ / API 29+).
3. Abra o **Escudo Spam** e toque em **Ativar como Bloqueador Padrão**.

> **Testado em:** Samsung Galaxy S23 FE (Android 16 / One UI). Deve funcionar em qualquer aparelho com Android 10+ (API 29+), podendo variar conforme o filtro nativo e a gestão de bateria da fabricante. Testou em outro aparelho? Compartilhe seu relato na [Issue #14](https://github.com/RixusDev/escudo-spam/issues/14).
>
> **Idiomas e Regiões:** Interface nativa em **Português (BR)**, **Inglês** e **Espanhol** (segue o idioma do Android ou pode ser trocada em 1 toque na aba **Config**). Funciona com números **brasileiros e internacionais** — suporta prefixos/códigos de país globais (`0303`, `1800`, `44`), DDDs brasileiros de 2 dígitos (`+55`, operadora `0XX`), códigos de área de 3 dígitos dos EUA/Canadá (`+1 NXX...`) e lista negra/branca por correspondência exata ou sufixo. O prefixo `0303` vem pré-preenchido automaticamente no Brasil (`BR`) e vazio em outras regiões.

### Como atualizar

Como o **Escudo Spam** é 100% offline, ele não busca atualizações sozinho. Para atualizar sem perder suas regras, listas e contadores, baixe o novo `escudo-spam.apk` em [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest) e instale **por cima do app atual, sem desinstalar** (e, se quiser, exporte um backup JSON antes).

#### Atualizações automáticas via Obtainium (mantendo 0 permissões)

[![Obter no Obtainium](https://img.shields.io/badge/Obter_no-Obtainium-6A1B9A?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RixusDev/escudo-spam)

1. Instale o [Obtainium](https://github.com/ImranR98/Obtainium).
2. Toque no selo acima (ou em **Adicionar App** e cole `https://github.com/RixusDev/escudo-spam`).
3. O Obtainium avisa sempre que sair uma Release nova e atualiza o APK com 1 toque, mantendo o **Escudo Spam** 100% offline.

### Como desinstalar com segurança

Use o botão **Config → Dados e Limpeza → Desinstalar e apagar tudo** dentro do app para apagar todas as regras, listas, histórico, arquivos temporários e cache antes de abrir a tela do Android para concluir a desinstalação (sem nenhuma permissão extra) — ou desinstale normalmente pelas Configurações do Android (`adb uninstall com.rixus.spamblocker`).

## Privacidade e Segurança

- **Zero permissões solicitadas:** não pede acesso à internet (`INTERNET`), contatos (`READ_CONTACTS`), armazenamento nem localização.
- **100% offline:** todas as regras, listas e históricos ficam armazenados localmente em `SharedPreferences` com `MODE_PRIVATE`. A exportação/importação JSON usa o seletor nativo do Android (Storage Access Framework, 0 permissões).
- **Hardened:** `android:allowBackup="false"` e `android:debuggable="false"`.
- **Serviço protegido:** `SpamCallScreeningService` exige `android.permission.BIND_SCREENING_SERVICE` (apenas o Android Telecom pode invocá-lo).

## Como funciona no Android (Observações importantes)

- **Precisa estar como bloqueador padrão:** após instalar, abra o app e toque em **Ativar como Bloqueador Padrão** para que o Android passe a enviar as chamadas para o `SpamCallScreeningService`.
- **O bloqueio nativo do aparelho roda primeiro:** se o número já estiver bloqueado na lista nativa do app Telefone ou pelo filtro da fabricante (como Samsung Smart Call / Bloqueio Automático), o sistema rejeita a ligação *antes* de acionar o Escudo Spam — nesse caso ela não aparece no contador nem no histórico do app.
- **Contatos salvos não são enviados ao app:** nas versões atuais do Android, por política de privacidade do sistema, chamadas de números salvos na sua agenda não são repassadas para apps de `CallScreeningService` de terceiros. O Escudo Spam analisa apenas números fora dos seus contatos.
- **Otimização de bateria:** em aparelhos com economia agressiva em segundo plano (como Samsung One UI *Suspensão profunda*, Xiaomi, etc.), recomenda-se configurar **Configurações → Aplicativos → Escudo Spam → Bateria → Sem restrições** para garantir que o serviço responda dentro do limite de 5 segundos do Android.

## Recursos

- **Interface organizada em 4 abas:**
  - **Bloqueio:** controle principal, status do bloqueador padrão, contadores **Hoje / 7 dias / Total** e resumo compacto do histórico (clique para ver o histórico completo).
  - **Regras:** chips clicáveis para prefixos e DDDs recomendados, bloqueio silencioso, **Simulador de Regras** embutido e atalho de **Exportar / Importar regras (JSON)**.
  - **Listas:** **Lista Negra** e **Lista Branca** em chips interativos + cartão dedicado de **Números Bloqueados** com botão **Permitir** em 1 toque e botão **Limpar**.
  - **Config:** **Comportamento** (bloquear fora dos contatos, chamada repetida em 3 min, privados/ocultos e **Exceção por horário / expediente**), **Dados e Limpeza** (exportar/importar JSON, 3 botões de limpeza para temporários, cache ou ambos, limpar histórico, restaurar padrão e **Desinstalar e apagar tudo**), **Aparência e Idioma** (tema Sistema/Escuro/Claro + seletor de idioma com bandeiras `PT` / `EN` / `ES`) e **Sobre** (versão, GitHub, Obtainium, licença MIT e transparência de IA).
- **Prefixos e DDDs configuráveis:** bloqueia prefixos e códigos de país globais (`0303`, `1800`, `44`, `114000`), DDDs brasileiros de 2 dígitos (`+55`, operadora `0XX`) e códigos de área de 3 dígitos dos EUA/Canadá (`+1 NXX...`).
- **Bloquear tudo fora dos contatos (opcional, 0 permissões):** bloqueia desconhecidos sem pedir `READ_CONTACTS`, com opção de **permitir chamada repetida em 3 min** e **exceção por horário de expediente** (pausa o bloqueio de desconhecidos no horário escolhido mantendo a Lista Negra ativa).

## FAQ (Perguntas Frequentes)

### 1. Como testar minhas regras de bloqueio com segurança?
Abra a aba **Regras** e use o cartão **Simulador de Regras**. Digite qualquer número (ex.: `03031234567`) ou toque em um dos testes rápidos e pressione **Testar agora** para ver se ele seria bloqueado ou permitido sem fazer ligações reais.

### 2. O que acontece se um número estiver na lista branca e na lista negra?
**A lista branca sempre tem prioridade.** Se um número estiver cadastrado na sua lista branca, o Escudo Spam sempre permitirá a chamada, mesmo que ele corresponda à lista negra, DDDs bloqueados ou prefixos de spam.

### 3. Como fazer backup das minhas regras antes de trocar de celular?
Vá em **Regras** (ou **Config → Dados e Limpeza**) e toque em **Exportar regras e listas (JSON)** para salvar um arquivo de backup onde preferir usando o seletor nativo do Android (0 permissões). No celular novo, toque em **Importar regras e listas (JSON)**.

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

> **Aviso sobre a chave de assinatura:** Se você compilar do código-fonte gerando sua própria keystore local, o Android não permitirá instalar esse APK por cima do APK oficial da Release porque a assinatura é diferente. Nesse caso, exporte suas regras em JSON, desinstale o app, instale sua compilação e importe o backup.

### Instalar via ADB

```bash
adb install -r build/escudo-spam.apk
```

## Licença

Distribuído sob a licença [MIT](LICENSE).
