# Tugas besar PBO semester ganjil

## npm 5024 [Toko oleh-oleh]

cara cek koneksi database

```
cd /d/pos-baker-5024
javac -cp "lib/*" -d out src/com/oleholehpos/config/EnvConfig.java src/com/oleholehpos/config/DatabaseConnection.java src/com/oleholehpos/config/TestKoneksi.java
java -cp "out;lib/*" com.oleholehpos.config.TestKoneksi
```

cara run app
```
cd /d/pos-baker-5024
rm -rf out
javac -cp "lib/*" -d out $(find src -name "*.java")
java -cp "out;lib/*" com.oleholehpos.Main
```
