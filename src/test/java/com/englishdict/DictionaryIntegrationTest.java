package com.englishdict;

import static org.assertj.core.api.Assertions.assertThat;

import com.englishdict.dictionary.DictionaryService;
import com.englishdict.user.PersonalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:englishdict;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.owner-password=integration-test-only"
})
class DictionaryIntegrationTest {
    @Autowired DictionaryService dictionary;
    @Autowired PersonalService personal;

    @Test
    void multipleSensesAndWordFormsArePreserved() {
        var bank = dictionary.lookup("BANK");
        assertThat(bank).isNotNull();
        assertThat(bank.senses()).hasSize(3);
        assertThat(bank.senses().get(0).glossZh()).isEqualTo("银行");
        assertThat(bank.senses().get(1).glossZh()).contains("河岸");
        assertThat(bank.senses().get(1).examples().get(0).translationZh()).contains("河岸");
        assertThat(dictionary.lookup("banks").id()).isEqualTo(bank.id());
        assertThat(dictionary.suggestions("ba", 8)).extracting("headword").contains("bank");
    }

    @Test
    void favoritesAreIdempotentAndHistoryIsExplicit() {
        var bank = dictionary.lookup("bank");
        assertThat(personal.history("owner", 10)).isEmpty();
        personal.save("owner", bank.id());
        personal.save("owner", bank.id());
        assertThat(personal.favorites("owner")).hasSize(1);
        personal.record("owner", bank.id());
        assertThat(personal.history("owner", 10)).hasSize(1);
        personal.remove("owner", bank.id());
        assertThat(personal.favorites("owner")).isEmpty();
    }
}
