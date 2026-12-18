package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "5, 0", "6, 5000", "17, 5000", "18, 10000",
            "64, 10000", "65, 4000", "120, 4000"})
    @DisplayName("basePrice: бүх хүчинтэй насны зааг зөв үнэ өгнө")
    void basePriceAtBoundaries(int age, int expectedPrice) {
        assertEquals(expectedPrice, tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"-1", "121"})
    @DisplayName("basePrice: хүчинтэй мужаас гаднах нас exception өгнө")
    void basePriceOutsideValidRangeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @Test
    @DisplayName("finalPrice: бүлгийн зааг 9 хүн дээр хөнгөлөлтгүй")
    void groupOfNineGetsNoDiscount() {
        assertEquals(10000, tp.finalPrice(30, false, 9));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдрийн нэмэгдэл яг 20 хувь")
    void weekendMarkupIsTwentyPercent() {
        assertEquals(12000, tp.finalPrice(30, true, 1));
    }

    @Test
    @DisplayName("finalPrice: бүлгийн хөнгөлөлт weekend нэмэгдлийн дараа тооцогдоно")
    void groupDiscountAppliesAfterWeekendMarkup() {
        assertEquals(10200, tp.finalPrice(30, true, 10));
    }
}
