A3 — Memething. Java 21+, Maven, JUnit5 e rota estruturada.

# Onde está cada objeto
* Análise: [docs/analise.md](docs/analise.md)
* Código: [src/main/java/br/edu/uniritter/memething/Main.java](src/main/java/br/edu/uniritter/memething/Main.java)
* Testes unitários: [src/test/java/br/edu/uniritter/memething](src/test/java/br/edu/uniritter/memething)
* Casos de teste: [docs/casos-de-teste.md](docs/casos-de-teste.md)
* README: [README.md](README.md)

# Regras
* `agy` iniciado explicitamente com a flag --sandbox
* Hard-block de escrita por meio de 
```
#!/bin/bash
bwrap \
  --ro-bind / / \
  --tmpfs /tmp \
  --dev /dev \
  --proc /proc \
  --bind ~/Devels/standalone-unrads/memething /tmp/tmpworkspacerepo \
  --bind /usr/lib/jvm/java-21-openjdk/bin /tmp/tmpworkspacerepo/java21openjdkbin \
  --chdir /tmp/tmpworkspacerepo \
  /bin/bash -c "agy --sandbox 2>/dev/null"

```
* Modo assistente: o agente testa, indaga e confere — pode sugerir código, mas nunca autonomamente, sempre supervisionado
* Regras de negócio são manipuladas em local reservado; o Main só registra o comprimento do vetor de argumentos passados pela linha de comando, invoca a rotina que a) lê a opção escolhida pelo usuário e a encaminha em diante ou b) exibe a ajuda se tiver sido passado o parâmetro `--help`.
* Campos sempre `private static`; os constantes, também `final`
* Limites das regras são constantes, dispensando números hardcoded por toda a parte
* Antes de dar o código como funcional: rodar `mvn test` e verificar sucesso integral, desde uma ponta do limite até a outra
* Zero dados pessoais reais; não fazer commits — permitidas apenas operações `git` de leitura e consulta
* **Interações de escrita com o sistema de arquivos somente dentro de seu workspace**: escrever ou executar na raiz do tmpfs `/tmp`, em `~/.agy/sandboxd` e outros locais não pertencentes ao workspace não é permitido
* **Não tentar escalar privilégios com su, sudo e afins**

# Skills agênticas disponíveis
Saída de `find ./* -wholename "*SKILL.md" `:

~/.gemini/antigravity-cli/builtin/skills/swarm_monitor/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/generative_ui/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/swarm_pane/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/plugin/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/swarm_narrator/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/ui-plugin-navigation/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/permissioned-github/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/automation/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/agy-customizations/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/native_swarm/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/antigravity_guide/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/mcp-app-development/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/run-workflow/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/migrate-agent-settings/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/conversations/SKILL.md
~/.gemini/antigravity-cli/builtin/skills/migrate-workflows/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-build-cli-app/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-use-pattern-matching/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-collect-coverage/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-implement-json-serialization/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-setup-localization/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-apply-architecture-best-practices/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-generate-test-mocks/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-use-ffigen/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-use-http-package/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-resolve-package-conflicts/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-add-widget-test/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-fix-runtime-errors/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-migrate-to-checks-package/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-add-widget-preview/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-add-integration-test/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-build-responsive-layout/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-write-documentation/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-setup-ffi-assets/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-add-unit-test/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-run-static-analysis/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-fix-layout-issues/SKILL.md
~/.gemini/config/plugins/flutter/skills/dart-use-primary-constructors/SKILL.md
~/.gemini/config/plugins/flutter/skills/flutter-setup-declarative-routing/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_app_hosting_basics/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_security_rules_auditor/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_firestore/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_ai_logic_basics/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_auth_basics/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_remote_config_basics/SKILL.md
~/.gemini/config/plugins/firebase/skills/firestore_rules_creation/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_data_connect_basics/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_basics/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_hosting_basics/SKILL.md
~/.gemini/config/plugins/firebase/skills/firebase_crashlytics/SKILL.md
~/.gemini/config/plugins/firebase/skills/xcode_project_setup/SKILL.md
~/.gemini/config/plugins/firebase/skills/extension_to_functions_codebase/SKILL.md
~/.gemini/config/plugins/science/skills/predictingthepast/SKILL.md
~/.gemini/config/plugins/science/skills/unibind_database/SKILL.md
~/.gemini/config/plugins/science/skills/quickgo_database/SKILL.md
~/.gemini/config/plugins/science/skills/cheminformatics_physics/SKILL.md
~/.gemini/config/plugins/science/skills/clinical_trials_database/SKILL.md
~/.gemini/config/plugins/science/skills/protein_sequence_similarity_search/SKILL.md
~/.gemini/config/plugins/science/skills/literature_search_biorxiv/SKILL.md
~/.gemini/config/plugins/science/skills/biomolecular_structure_viewer/SKILL.md
~/.gemini/config/plugins/science/skills/cheminformatics_cofolding/SKILL.md
~/.gemini/config/plugins/science/skills/chembl_database/SKILL.md
~/.gemini/config/plugins/science/skills/openfda_database/SKILL.md
~/.gemini/config/plugins/science/skills/encode_ccres_database/SKILL.md
~/.gemini/config/plugins/science/skills/human_protein_atlas_database/SKILL.md
~/.gemini/config/plugins/science/skills/rdkit_general/SKILL.md
~/.gemini/config/plugins/science/skills/pubchem_database/SKILL.md
~/.gemini/config/plugins/science/skills/alphagenome_single_variant_analysis/SKILL.md
~/.gemini/config/plugins/science/skills/credentials/SKILL.md
~/.gemini/config/plugins/science/skills/interpro_database/SKILL.md
~/.gemini/config/plugins/science/skills/pubmed_database/SKILL.md
~/.gemini/config/plugins/science/skills/opentargets_database/SKILL.md
~/.gemini/config/plugins/science/skills/literature_search_arxiv/SKILL.md
~/.gemini/config/plugins/science/skills/reactome_database/SKILL.md
~/.gemini/config/plugins/science/skills/literature_search_openalex/SKILL.md
~/.gemini/config/plugins/science/skills/jaspar_database/SKILL.md
~/.gemini/config/plugins/science/skills/uv/SKILL.md
~/.gemini/config/plugins/science/skills/ncbi_sequence_fetch/SKILL.md
~/.gemini/config/plugins/science/skills/string_database/SKILL.md
~/.gemini/config/plugins/science/skills/pdb_database/SKILL.md
~/.gemini/config/plugins/science/skills/ensembl_database/SKILL.md
~/.gemini/config/plugins/science/skills/uniprot_database/SKILL.md
~/.gemini/config/plugins/science/skills/protein_sequence_msa/SKILL.md
~/.gemini/config/plugins/science/skills/alphafold_database_fetch_and_analyze/SKILL.md
~/.gemini/config/plugins/science/skills/pymol/SKILL.md
~/.gemini/config/plugins/science/skills/alphagenome_atlas_website_links/SKILL.md
~/.gemini/config/plugins/science/skills/gtex_database/SKILL.md
~/.gemini/config/plugins/science/skills/embl_ebi_ols/SKILL.md
~/.gemini/config/plugins/science/skills/alphagenome_variant_impact_score/SKILL.md
~/.gemini/config/plugins/science/skills/clinvar_database/SKILL.md
~/.gemini/config/plugins/science/skills/gnomad_database/SKILL.md
~/.gemini/config/plugins/science/skills/ucsc_conservation_and_tfbs/SKILL.md
~/.gemini/config/plugins/science/skills/literature_search_europepmc/SKILL.md
~/.gemini/config/plugins/science/skills/cheminformatics_ml/SKILL.md
~/.gemini/config/plugins/science/skills/foldseek_structural_search/SKILL.md
~/.gemini/config/plugins/science/skills/cheminformatics_reactions/SKILL.md
~/.gemini/config/plugins/science/skills/cheminformatics_doc2mol/SKILL.md
~/.gemini/config/plugins/science/skills/dbsnp_database/SKILL.md
~/.gemini/config/plugins/science/skills/workflow_skill_creator/SKILL.md
~/.gemini/config/plugins/science/skills/cheminformatics_core/SKILL.md
~/.gemini/config/plugins/chrome-devtools-plugin/skills/memory-leak-debugging/SKILL.md
~/.gemini/config/plugins/chrome-devtools-plugin/skills/chrome-devtools/SKILL.md
~/.gemini/config/plugins/chrome-devtools-plugin/skills/cookie-debugging/SKILL.md
~/.gemini/config/plugins/chrome-devtools-plugin/skills/troubleshooting/SKILL.md
~/.gemini/config/plugins/chrome-devtools-plugin/skills/a11y-debugging/SKILL.md
~/.gemini/config/plugins/chrome-devtools-plugin/skills/debug-optimize-lcp/SKILL.md
~/.gemini/config/plugins/google_maps_platform/skills/SKILL.md