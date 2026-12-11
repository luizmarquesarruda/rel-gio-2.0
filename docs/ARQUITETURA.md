# Arquitetura do Relógio 2.0

## Plataforma atual

A implementação em andamento é um protótipo Android nativo em Kotlin. Não há uma aplicação React Native nesta fase. O GT3 MAX é tratado como dispositivo BLE/GATT genérico; não presumir Wear OS, chipset ou SDK proprietário.

## Camadas

1. **UI / Presentation** — telas, estado visual, acessibilidade e ações do usuário. Não conhece UUIDs nem payloads proprietários.
2. **Domain** — modelos de métricas/sessões, unidades, proveniência, qualidade, metas e casos de uso. Não depende de Android, BLE ou Wearfit Pro.
3. **Device / BLE transport** — scan, conexão GATT, callbacks, fila serial, descoberta, reconexão e encerramento. Não interpreta métricas.
4. **Device / GT3 MAX protocol** — perfil candidato, framing, parser e correlação de comandos/respostas. Só promove semântica após capturas repetíveis.
5. **Data / Local storage** — histórico e preferências locais, esquema versionado, origem e timestamps.
6. **Data / Health Connect** — adaptador separado para leitura/escrita, permissões por tipo, consentimento e idempotência.
7. **Platform** — APIs Android para Bluetooth Classic, mídia, chamadas, alarmes, notificações, câmera e permissões.
8. **Privacy & diagnostics** — consentimento, minimização, retenção e logs sem conteúdo sensível.

## Estado real nesta PR

- MainActivity.kt ainda concentra apresentação, permissões BLE e conexão/ciclo GATT. A consulta agregada de passos do Health Connect foi extraída para data/healthconnect.
- domain/health/HealthMetricSample.kt foi criado como modelo Kotlin puro para tipo, unidade, origem, timestamps e estado de validação. Não recebe bytes BLE nem grava dados.
- O contrato exige unidade compatível, valores finitos/não negativos, timestamp de recebimento e origem explícita; passos são inteiros e SpO₂ fica no intervalo de 0 a 100.
- METT tem unidade MET e não é convertido automaticamente em calorias. Pressão arterial/SpO₂ não são tratados como medições clínicas.
- SerialGattOperationQueue foi isolada em device/ble/gatt.
- WearfitProtocolProfile, WearfitAbFrame e WearfitAbFrameParser foram isolados em device/gt3max/protocol. O nome do pacote não confirma chipset nem identidade do dispositivo.
- Os testes acompanham os pacotes correspondentes; os testes do contrato Domain verificam unidades, limites e preservação de origem.
- Notification Listener permanece na variante companion; diagnostic não deve declarar essa capacidade.
- Health Connect é acessado pelo HealthConnectStepsRepository em data/healthconnect; MainActivity consome resultado tipado e não monta consultas Health Connect.
- Não foram adicionados serviços, permissões ou escritas BLE proprietárias.

## Regras de dependência

- UI → Domain; UI não importa UUIDs ou parser.
- BLE transport → Android Bluetooth; não depende da camada de saúde.
- Driver/protocolo → Kotlin puro e bytes; não depende de Android UI.
- Domain → Kotlin/JDK; sem Android SDK.
- Health Connect adapter → Domain + API Health Connect; leitura atual é somente leitura e nunca atribui um agregado multiorigem ao GT3 MAX.
- Storage → Domain; conserva origem, timestamps, qualidade e versão do esquema.
- Platform adapters → APIs Android com permissões mínimas.

## Contrato mínimo de métrica

O contrato implementado está em [CONTRATO-METRICAS-SAUDE.md](CONTRATO-METRICAS-SAUDE.md). Ele registra tipo, valor, unidade, origem, instante de recebimento, instante da medição quando disponível e estado de validação. Ausência não é zero; estimativa não é medição confirmada; bytes desconhecidos permanecem brutos.

## Segurança de comandos

- Manter somente leituras GATT e CCCD padrão nas ações explícitas existentes.
- Sem NUS RX, comando proprietário, calibração, lock/unlock, vibração, mudança de idioma/hora, reset, factory restore ou OTA nesta fase.
- Chamadas e áudio Classic são canais separados do BLE de sensores.
- Qualquer permissão nova exige recurso funcional, finalidade clara, consentimento e teste de revogação.

## Sequência de extração

1. Isolar utilitários puros e testes sem mudar comportamento (concluído parcialmente).
2. Extrair scan/máquina de estados GATT de MainActivity para device/ble/core, preservando fila e callbacks antigos.
3. Criar armazenamento local versionado de amostras e sessões, com deduplicação e migrações testadas.
4. Extrair Health Connect para data/healthconnect.
5. Criar persistência local versionada e repositório para o modelo Domain.
6. Implementar parsers somente após evidência repetível por métrica.
7. Extrair adaptadores Platform quando os recursos Android forem priorizados.

Cada extração deve ser pequena, testada e reversível. Não misturar refatoração com engenharia reversa de protocolo.

## Inteligência local (Fase 1)

- `domain/intelligence/DailyActivityObservation.kt`: agregado diário com origem e estado de validação.
- `domain/intelligence/ActivityTrendEngine.kt`: comparação determinística de 7 dias contra 7 dias, sem dependências Android/BLE.
- O motor recusa mistura de fontes e exige validação física para amostras atribuídas ao GT3 MAX.
- Escopo e limites: [IA-LOCAL-FASE-1.md](IA-LOCAL-FASE-1.md).


## Inteligência local — Fase 2

- data/intelligence/DailyActivityHistoryRepository.kt: repositório de observações diárias com chave única por dia/origem, idempotência e rejeição de atualização antiga.
- data/intelligence/DailyActivityHistoryCodec.kt: formato binário versionado (schema 1), ordenação estável, validação de integridade, duplicidade, tamanho e contagem.
- data/intelligence/DailyActivityHistoryAtomicFile.kt: armazenamento privado do app com escrita atômica e recuperação gerenciada por Android AtomicFile.
- Arquivos corrompidos e schemas futuros permanecem somente leitura; capacidade de 4.000 observações sem descarte automático.
- Escopo: IA-LOCAL-FASE-2.md.


## Inteligência local — Fase 3: integração Health Connect

- `data/healthconnect/HealthConnectActivityHistorySync.kt` importa somente o dia local anterior já completo.
- O início e o fim do dia são calculados com `ZoneId`; dias com 23 ou 25 horas são tratados pelo calendário, não por duração fixa.
- Agregado ausente permanece `null`; origem `HEALTH_CONNECT_AGGREGATE` e estado `UNVALIDATED` são preservados.
- O agregado não é atribuído ao GT3 MAX, pois Health Connect pode combinar dados do telefone e de outras fontes autorizadas.
- A sincronização ocorre no ciclo da Activity; não foi criado trabalho em segundo plano.
- Escopo: [IA-LOCAL-FASE-3.md](IA-LOCAL-FASE-3.md).
