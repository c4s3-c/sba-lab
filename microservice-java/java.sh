# 1. Instalar SDKMAN
curl -s "https://get.sdkman.io" | bash

# 2. Cargar SDKMAN en la sesión actual
source "$HOME/.sdkman/bin/sdkman-init.sh"

# 3. Instalar Java 21 (distribución Temurin de Eclipse, la más usada en producción)
sdk install java 21.0.7-tem

# 4. Verificar
java -version
