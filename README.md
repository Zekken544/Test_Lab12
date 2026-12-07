# Лаборатори 12 — Загварт суурилсан тест

**Оюутан:** М. Билгүүн-Эрдэнэ  
**Оюутны код:** B222270046

## Хэрэгслийн хувилбар

```text
> java -version
openjdk version "17.0.21.0.2" 2026-10-22 LTS
OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.0.2+1-LTS, mixed mode, sharing)

> mvn -version
Apache Maven 3.10.1 (3afd8084b5629f80b97750906a719879ed4cd283)
Maven home: C:\Users\satan\Downloads\apache-maven-3.10.1-bin\apache-maven-3.10.1
Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
Default locale: en_US, platform encoding: Cp1252, time zone: Asia/Ulaanbaatar
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## A — Бохь зарагч машины төлөвийн загвар

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / зоос авна (true)
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй (false)
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй (false)
    IDLE --> IDLE : refill(n) [n > 0] / үлдэгдлийг нэмнэ (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлчийн бохийг гаргана (true)
    READY --> READY : refill(n) [n > 0] / үлдэгдлийг нэмнэ (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / үлдэгдлийг нэмнэ (true)
```

Загварт 13 шилжилт, эхлэлийн 2 сум бий. `refill(n)`-д `n <= 0` бол `false` буцааж, үлдэгдэл болон төлөвийг хэвээр үлдээнэ.

## B — Шилжилтийн тест

| № | Эх төлөв | Үйлдэл | Нөхцөл | Очих төлөв | Тестийн метод |
|---:|---|---|---|---|---|
| 1 | Эхлэл | Үүсгэх | `n > 0` | IDLE | `startsIdleWithStock` |
| 2 | Эхлэл | Үүсгэх | `n == 0` | SOLD_OUT | `startsSoldOutWithoutStock` |
| 3 | IDLE | `insertCoin` | — | READY | `idleInsertMovesToReady` |
| 4 | IDLE | `ejectCoin` | — | IDLE | `idleEjectIsIgnored` |
| 5 | IDLE | `turnCrank` | — | IDLE | `idleTurnIsIgnored` |
| 6 | IDLE | `refill(n)` | `n > 0` | IDLE | `idleRefillKeepsIdle` |
| 7 | READY | `insertCoin` | — | READY | `readyInsertIsRejected` |
| 8 | READY | `ejectCoin` | — | IDLE | `readyEjectMovesToIdle` |
| 9 | READY | `turnCrank` | `gumballs > 1` | IDLE | `readyTurnWithStockLeftMovesToIdle` |
| 10 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `readyTurnWithLastGumballMovesToSoldOut` |
| 11 | READY | `refill(n)` | `n > 0` | READY | `readyRefillKeepsReady` |
| 12 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOutInsertIsRejected` |
| 13 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOutEjectIsIgnored` |
| 14 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOutTurnIsIgnored` |
| 15 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOutRefillMovesToIdle` |

[Тестийн лог](results/mvn-test-B.txt)-д 15 тест бүгд тэнцсэн (`BUILD SUCCESS`, exit code `0`). Тестүүд 13 шилжилт, 2 эхлэлийн төлөвийн хүлээгдсэн үр дүнг шалгасан. Эдгээр шалгалтаар үйлдлийн олон алхамт дараалал бүрд инвариантууд биелэх эсэхийг тогтоох боломжгүй.

## C — Хязгаартай төлөв шалгалт

[Checker-ийн лог](results/checker-bug.txt)-т 0–5 алхамтай 4095 дараалал шалгахад 196 нь инвариант зөрчсөн. Хамгийн богино жишээ нь анхны үлдэгдэл 1 үед `insertCoin → turnCrank` байв. Машин `SOLD_OUT` төлөвт орсон ч `hasCoin()` нь `true` хэвээр байсан тул I3 зөрчигдсөн. B хэсгийн сүүлчийн бохь гаргах тест төлөв, үлдэгдэл, гаргасан тоо болон буцаах утгыг шалгасан ч `hasCoin()`-ийг шалгаагүй.