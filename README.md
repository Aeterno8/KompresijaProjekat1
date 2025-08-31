# KompresijaProjekat1

Java 21

## Build

```bash
mvn compile
```

## Run

Pokrenite fajl main, nakon njegovog pokretanja pise se entropija fajlova `sample.bin` i `sample.txt`, nakon toga se sva cetiri algoritma rade kompresiju i dekompresiju, proveravaju se orginalni fajlovi i dekompresovani fajlovi. Na kraju se ispisuju rezultati.

sample fajlovi su kreirani sledecim komandama :

```bash
dd if=/dev/urandom of=sample.bin bs=1M count=5
```

```bash
base64 /dev/urandom | head -c 5000000 > sample.txt
```

Oba imaju priblizno 5mb.