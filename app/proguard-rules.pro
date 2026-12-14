# Sidekicker — regras R8.
# O app não usa reflexão própria; Compose, DataStore e AndroidX já trazem suas regras de consumidor.
# O código é aberto e o mapping não é guardado: sem ofuscação, os erros do log ficam legíveis.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable
