$env:JAVA_HOME = "C:\Program Files\Java\jdk1.8.0_202"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location "d:\IdeaProject\question-paper\backend"

# Check if maven-wrapper.jar exists
$wrapperJar = "d:\IdeaProject\question-paper\backend\.mvn\wrapper\maven-wrapper.jar"
if (-not (Test-Path $wrapperJar)) {
    Write-Host "Downloading maven-wrapper.jar..."
    $wrapperUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

    # Download
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $wrapperUrl -OutFile $wrapperJar
    Write-Host "Download completed"
}

# Run Maven
$javaExe = "$env:JAVA_HOME\bin\java.exe"
$jvmConfig = "d:\IdeaProject\question-paper\backend\.mvn\jvm.config"
$jvmOpts = ""
if (Test-Path $jvmConfig) {
    $jvmOpts = Get-Content $jvmConfig
}

$projectDir = "d:\IdeaProject\question-paper\backend"

Write-Host "Starting Maven build..."
& $javaExe $jvmOpts $env:MAVEN_OPTS -classpath $wrapperJar "-Dmaven.multiModuleProjectDirectory=$projectDir" org.apache.maven.wrapper.MavenWrapperMain clean package -DskipTests