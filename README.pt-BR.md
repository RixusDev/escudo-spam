# Escudo Spam

[🇺🇸 English](README.md) | **🇧🇷 Português (BR)** | [🇪🇸 Español](README.es.md)

[![Última Release](https://img.shields.io/github/v/release/RixusDev/escudo-spam?style=flat-square&color=2563EB)](https://github.com/RixusDev/escudo-spam/releases/latest)
[![CI Build e Testes](https://img.shields.io/github/actions/workflow/status/RixusDev/escudo-spam/ci.yml?branch=main&style=flat-square&label=CI)](https://github.com/RixusDev/escudo-spam/actions)
[![Android 10+](https://img.shields.io/badge/Android-10%2B%20(API%2029%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/RixusDev/escudo-spam/releases/latest)
[![Licença: MIT](https://img.shields.io/badge/Licen%C3%A7a-MIT-blue?style=flat-square)](LICENSE)

Bloqueador local e leve (~110 KB) de chamadas de telemarketing e spam para Android (API 29+), construído sobre a API oficial `CallScreeningService`, **sem dependências externas**, **sem acesso aos contatos** e com **bloqueio de chamadas 100% offline**.

---

## Capturas de Tela (v1.6)

| Bloqueio, Pausa e Gráficos (7 dias) | Regras, Curingas e Simulador |
| :---: | :---: |
| <img src="docs/preview-pt-1.png" alt="Escudo Spam v1.6 — Aba Bloqueio" width="260" /> | <img src="docs/preview-pt-2.png" alt="Escudo Spam v1.6 — Aba Regras" width="260" /> |

| Listas com Busca e Bloqueados | Config, Dias da Semana e Updates |
| :---: | :---: |
| <img src="docs/preview-pt-3.png" alt="Escudo Spam v1.6 — Aba Listas" width="260" /> | <img src="docs/preview-pt-4.png" alt="Escudo Spam v1.6 — Aba Config" width="260" /> |

---

## Transparência e Desenvolvimento

Este projeto foi criado com **ajuda de IA** para resolver um incômodo real do dia a dia (ligações diárias de telemarketing sem querer liberar acesso à agenda para apps fechados de identificação de chamadas).

Por isso, o código foi mantido propositalmente **pequeno e fácil de auditar**:
- Apenas **8 arquivos Java puros** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`, `UpdateChecker`, `ApkUpdateProvider`)
- **Sem bibliotecas de terceiros**, sem Gradle/AndroidX pesado, sem analytics e sem rastreadores
- **Apenas 2 permissões** no `AndroidManifest.xml` (`INTERNET` e `REQUEST_INSTALL_PACKAGES`), usadas **exclusivamente** para verificar e instalar Releases oficiais do GitHub com **validação SHA-256** — nunca pede `READ_CONTACTS`, armazenamento nem localização

Revisões de código, sugestões e pull requests são muito bem-vindos.

## Download (APK pronto)

Baixe o APK assinado diretamente na página de [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Baixe `escudo-spam.apk` na release mais recente (acompanha `escudo-spam.apk.sha256` para conferência).
2. Instale no celular Android (Android 10+ / API 29+).
3. Abra o **Escudo Spam** e toque em **Ativar como Bloqueador Padrão**.

> **Idiomas e Regiões:** Interface nativa em **Português (BR)**, **Inglês** e **Espanhol** (segue o Android ou troca em 1 toque em **Config** com bandeiras). Suporta prefixos globais (`0303`, `1800`, `+44`, `900`, `800`), curingas `*` (`11999*`, `*4004*`), DDDs brasileiros de 2 dígitos (`+55`, operadora `0XX`) e códigos de área dos EUA/Canadá (`+1 NXX...`).

### Como atualizar

- **Atualizador interno via GitHub (v1.6+):** Verifica automaticamente `api.github.com/repos/RixusDev/escudo-spam/releases/latest` no máximo 1 vez a cada 24h usando `ETag` (`304 Not Modified`). Quando sair uma versão nova, aparece um banner no topo com botão **Ver novidades** e **Atualizar** (baixa, confere o **SHA-256** e abre o instalador direto no app, com opção reserva pelo navegador). Pode ser desativado a qualquer momento em **Config → Sobre**.
- **Ou via Obtainium:**

[![Obter no Obtainium](https://img.shields.io/badge/Obter_no-Obtainium-6A1B9A?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RixusDev/escudo-spam)

### Como desinstalar com segurança

Use **Config → Dados e Limpeza → Desinstalar e apagar tudo** dentro do app para apagar permanentemente todas as regras, listas, histórico, arquivos temporários e cache antes de abrir a tela do Android para concluir a desinstalação — ou desinstale normalmente pelas Configurações do Android (`adb uninstall com.rixus.spamblocker`).

## Compatibilidade Testada

| Aparelho | Android / Sistema | Versão | Status | Data |
| :--- | :--- | :---: | :---: | :---: |
| Samsung Galaxy S23 FE | Android 16 / One UI | v1.6 | Verificado | 28/12/2026 |

Testou em Xiaomi, Motorola, Pixel ou Android 10–14? Compartilhe seu relato na [**Issue #14**](https://github.com/RixusDev/escudo-spam/issues/14) ou abra um [Relato de Compatibilidade](.github/ISSUE_TEMPLATE/compatibility.md).

## Privacidade e Segurança

- **Bloqueio 100% offline:** números recebidos, regras, listas e histórico nunca saem do aparelho (`SharedPreferences`, `MODE_PRIVATE`).
- **Zero acesso a contatos, arquivos ou localização:** a exportação/importação JSON usa o seletor nativo do Android (Storage Access Framework, 0 permissões).
- **Canal de atualização auditável:** `INTERNET` + `REQUEST_INSTALL_PACKAGES` conectam-se exclusivamente em HTTPS às Releases de `RixusDev/escudo-spam` com conferência `SHA-256` e limpeza automática do cache.
- **Hardened:** `android:allowBackup="false"`, `android:debuggable="false"` e `SpamCallScreeningService` exige `android.permission.BIND_SCREENING_SERVICE`.

## Como funciona no Android (Observações importantes)

- **Precisa estar como bloqueador padrão:** toque em **Ativar como Bloqueador Padrão** na tela inicial para o Android enviar as chamadas ao `SpamCallScreeningService`.
- **O bloqueio nativo do aparelho roda primeiro:** números já bloqueados no app Telefone ou pelo Samsung Smart Call são rejeitados *antes* do Escudo Spam ser acionado.
- **Contatos salvos não são enviados ao app:** por privacidade do Android moderno, chamadas de contatos salvos nunca passam por bloqueadores de terceiros.
- **Otimização de bateria:** em aparelhos com suspensão agressiva (Samsung *Suspensão profunda*, Xiaomi, etc.), configure **Configurações → Aplicativos → Escudo Spam → Bateria → Sem restrições**.

## Recursos

- **Interface em 4 abas com ícones vetoriais e pílula de status no topo:**
  - **Bloqueio:** indicador `Ativo`/`Pausado`/`Desligado`, **Pausa temporária** (`30 min` / `1 hora` com retorno automático), contadores **Hoje / 7 dias / Total**, **gráfico de barras de 7 dias** (toque nas barras para ver o dia), **barrinhas de motivos** e histórico expansível.
  - **Regras:** prefixos regionais (`BR`, `US`, `UK`, `ES`, `MX`), **curingas `*`** (`11999*`, `*4004*`), DDDs/códigos de área, modo **Apenas silenciar** vs. rejeitar na hora, **Simulador de Regras** mostrando o número normalizado e atalho **Exportar/Importar (JSON)**.
  - **Listas:** **busca em tempo real**, **Lista Negra** com curingas, **Lista Branca** (prioridade máxima) e **Números Bloqueados** com botões **Permitir**, **Bloquear** e **Copiar**.
  - **Config:** **Comportamento** (bloquear fora dos contatos, chamada repetida em 3 min, privados/ocultos e **Exceção por horário** com **dias da semana Seg–Dom** + **timeline visual 24h**), **Dados e Limpeza** (backup JSON, 3 botões para temporários/cache/ambos, limpar histórico, restaurar padrão e **Desinstalar e apagar tudo**), **Aparência e Idioma** (tema Sistema/Escuro/Claro + bandeiras `PT` / `EN` / `ES`) e **Sobre e Atualizações** (checagem automática GitHub, botão manual e Obtainium).

## FAQ (Perguntas Frequentes)

### 1. Como testar minhas regras com segurança?
Abra **Regras → Simulador de Regras**, digite qualquer número (ex.: `+55 015 11 4004-1234`) ou toque em um teste rápido e pressione **Testar agora** para ver o resultado e como o número foi normalizado.

### 2. O que acontece se um número estiver na Lista Branca e na Lista Negra?
**A Lista Branca sempre tem prioridade**, mesmo contra curingas da Lista Negra, DDDs ou bloqueio fora dos contatos.

### 3. Como fazer backup antes de trocar de celular?
Vá em **Regras** (ou **Config → Dados e Limpeza**) e toque em **Exportar regras e listas (JSON)**. No aparelho novo, toque em **Importar regras e listas (JSON)**.

## Como compilar do zero

Compila diretamente com OpenJDK 17 e Android SDK (`platforms;android-35` e `build-tools;35.0.0`), sem Gradle:

```bash
KEYSTORE_PASS="escolha-uma-senha" JAVA_HOME=/caminho/para/jdk17 ANDROID_SDK_ROOT=/caminho/para/android-sdk ./build.sh
```

Para rodar os testes unitários (**76 testes**, sem precisar do Android SDK):

```bash
javac --release 11 -d build/test-classes src/com/rixus/spamblocker/SpamRulesEngine.java tests/SpamRulesEngineTest.java
java -cp build/test-classes com.rixus.spamblocker.SpamRulesEngineTest
```

Veja o histórico completo de versões em [CHANGELOG.md](CHANGELOG.md).

## Licença

Distribuído sob a licença [MIT](LICENSE).
