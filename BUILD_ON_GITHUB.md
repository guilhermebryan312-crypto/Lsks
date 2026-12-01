# Gerar o APK pela nuvem usando o celular

1. Extraia este ZIP no celular.
2. Crie um repositório novo no GitHub (pode ser privado).
3. Envie o conteúdo desta pasta para a raiz do repositório, incluindo a pasta oculta `.github`.
4. Abra a aba **Actions** do repositório.
5. Se solicitado, permita GitHub Actions.
6. Execute **Build BLE A07 Diagnostic APK** com **Run workflow** (ou aguarde o build após enviar para `main`).
7. Abra a execução concluída e baixe o artefato **BLE-A07-Diagnostic-debug**.
8. Extraia o artefato e instale `app-debug.apk` no Galaxy A07.

O build é executado nos servidores do GitHub; não compila dentro do Termux.
O APK é apenas um diagnóstico BLE genérico. Ele não implementa nem imita o protocolo Pokémon GO Plus.
