$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
$MavenPath = Join-Path $PSScriptRoot ".maven\apache-maven-3.9.16\bin\mvn.cmd"
& $MavenPath -f (Join-Path $PSScriptRoot "pom.xml") @args
