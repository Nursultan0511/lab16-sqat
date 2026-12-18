# Лаб 16 — Тасалбарын үнийн тест

**Овог нэр:** Д. Нурсолтан<br>
**Оюутны код:** В232270039

## Орчны хувилбар (`results/versions.txt`)

```text
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.12.121+deb13-amd64", arch: "amd64", family: "unix"
```

## Тестийн дизайн

EP ангилал, BVA зааг болон тестийн төлөвлөгөө [test-design.md](test-design.md)-д байна. Энэ файл бөглөгдсөнөөр анхны `starter` commit (`0e65227`)-д орсон бөгөөд тестийн код нэмсэн `alham 1` commit (`81e0aca`)-оос өмнө байсан.

## Эхлэлийн хэмжилт

`results/mvn-verify-start.txt`-д starter-ийн 8 тест `BUILD SUCCESS` болсон. `results/jacoco-start.csv`-д мөрийн хамралт 18/18 (100%), салааны хамралт 15/16 (93.75%) байсан. Гэсэн ч `results/pit-start.txt`-д 31 мутантын 23 нь л устаж, 8 нь амьд үлдсэн (74%) — мөрийн 100% хамралт тестийн хүчийг батлаагүй.

## Репо ба main хамгаалалт

`lab16-sqat` нь public репо. `main` ruleset нь PR шаардаж, 0 approval тохируулж, `build` status check-ийг шаарддаг; force-push-ийг хориглож, bypass actor-гүй. Шууд push-ийн татгалзсан гаралт `results/direct-push-rejected.txt`-д байна.

## Илэрсэн алдаа

| № | Байрлал | Спецификаци | Илрүүлсэн тест ба гаралт | Төрөл |
|---|---------|-------------|--------------------------|-------|
| 1 | `TicketPricing.java:36` — `age <= 6` | 0–5 нас үнэгүй; 6–17 нас 5000 | `basePriceAtBoundaries`: `expected: <5000> but was: <0>` (`results/mvn-test-red.txt`) | Насны зааг, off-by-one |
| 2 | `TicketPricing.java:42` — `age > 65` | 65–120 нас 4000 | `basePriceAtBoundaries`: `expected: <4000> but was: <10000>` (`results/mvn-test-red.txt`) | Насны зааг, off-by-one |
| 3 | `TicketPricing.java:55` — `price / 20` нэмэгдэл | Weekend үед суурь үнэд 20% нэмнэ | `weekendMarkupIsTwentyPercent`: `expected: <12000> but was: <10500>`; мөн `groupDiscountAppliesAfterWeekendMarkup`: `expected: <10200> but was: <8925>` (`results/mvn-test-red.txt`) | Хувийн тогтмолын алдаа |

Алдааг засахдаа насны нөхцөлийг `<= 5`, `>= 65` болгож, weekend нэмэгдлийг 20%-иар тооцдог болгосон. Шинэ тестүүд болон засварласан код `mvn -B clean verify`-ээр шалгагдсан: 21 тест амжилттай, Checkstyle зөрчилгүй, JaCoCo `LINE_MISSED = 0` (`results/mvn-verify-fixed.txt`, `results/jacoco-fixed.csv`). Эхлэлийн 8 тестийн үр дүн `results/mvn-verify-start.txt`-д байна.

## PIT mutation testing

`results/pit-before.txt` ба `results/pit-after.txt`-ийн бодит Generated/Killed дүн:

| Үе | Generated | Killed | Survived | Score |
|----|-----------|--------|----------|-------|
| Starter, 8 тест (`pit-start.txt`) | 31 | 23 | 8 | 74% |
| Тестүүд нэмсний дараа (`pit-before.txt`) | 32 | 32 | 0 | 100% |
| Давтан ажиллуулалт (`pit-after.txt`) | 32 | 32 | 0 | 100% |

Starter-ийн 8 амьд мутантын 5 нь нөхцөлийн зааг өөрчлөлт, 1 нь нөхцөл хасах, 1 нь нөхцөлийн эрэмбэ, 1 нь арифметик операторын өөрчлөлт байв. `basePriceAtBoundaries` болон хүчинтэй мужийн тестүүд заагийн мутантуудыг; хүчингүй нас/бүлгийн exception шалгалтууд нөхцөлийн мутантуудыг; weekend болон бүлгийн яг үнийн assert-ууд арифметикийн мутантуудыг устгасан. Эцсийн 32 мутант бүгд устсан тул PIT алхамд нэмэлт тест шаардлагагүй байсан.

Мутаторын төрлөөрх эцсийн устгал (`pit-before.txt`, `pit-after.txt`): нөхцөлийн зааг 7/7, нөхцөл хасах/эрэмбэ 16/16, арифметик 5/5, primitive буцаах утга 4/4.

## Дүгнэлт

1. Эквивалент анги ба заагийн шинжилгээгээр насны ангиллын хилүүдийг тодорхойлсон.
2. 5/6 болон 64/65 заагийн тестүүд `basePrice` дахь хоёр off-by-one алдааг барив.
3. Weekend-ийн яг үнийн assert нь 20%-ийн оронд 5% нэмэгдэж байгааг илрүүлсэн.
4. Weekend ба бүлгийн хөнгөлөлтийг хамтад нь шалгасан тест нь тооцооны нийлмэл үр дүнг давхар баталгаажуулсан.
5. Эхлэлийн 8 тест анги дундах утгуудыг шалгаж, weekend-ийн хувьд зөвхөн үнэ өссөн эсэхийг шалгасан тул буруу хувь хэмжээг анзаараагүй.
6. Тиймээс эхлэлийн тестүүд ногоон байсан ч заагийн логик болон бодит үнэний алдааг илрүүлээгүй.
7. Эхлэлийн JaCoCo мөрийн хамралт 100% байсан ч энэ нь зөвхөн мөр ажилласныг хэмжиж, assert-ийн хүчийг хэмжээгүй.
8. Mutation score нь тестийн үед зориудаар өөрчилсөн кодыг тестүүд илрүүлж чадаж буй эсэхийг хэмжих тул хамралтаас өөр утгатай.
9. PIT starter дээр 31-ээс 23 мутант (74%) устгасан бол заагийн болон яг утгын тестүүдийн дараа 32-оос 32 (100%) мутант устсан.
10. Бодит ажилд эхлээд шаардлагаас тестийн загвар гаргаж, заагийн болон хүлээгдэж буй утгыг шалгаад, CI ба mutation шинжилгээгээр үлдсэн сул талыг эрт илрүүлнэ.

## Review

`review-checklist.md`-ийн зургаан чиглэлээр self-review хийж, PR #1 дээр хоёр inline сэтгэгдэл үлдээв.
