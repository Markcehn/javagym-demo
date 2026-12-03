# vendor/

第三方 jar 文件。jar 不进 git，新环境按下面步骤下载并核对。

## JUnit Platform Console Standalone 1.14.4（JUnit 5.14.4）

```bash
V=1.14.4
curl -fsS -o vendor/junit-platform-console-standalone-$V.jar \
  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/$V/junit-platform-console-standalone-$V.jar
echo "7c6968cbcaf4301c729f202b23b7d736c5d88be625fc7d27ad5d746146a8bc28  vendor/junit-platform-console-standalone-$V.jar" | sha256sum -c
```

最后一行必须输出 `OK`，否则删除文件重新下载。
