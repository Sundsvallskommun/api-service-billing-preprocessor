package se.sundsvall.billingpreprocessor.service.util;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static se.sundsvall.billingpreprocessor.service.util.VatCode.VAT_00_PERCENT;
import static se.sundsvall.billingpreprocessor.service.util.VatCode.VAT_06_PERCENT;
import static se.sundsvall.billingpreprocessor.service.util.VatCode.VAT_12_PERCENT;
import static se.sundsvall.billingpreprocessor.service.util.VatCode.VAT_25_PERCENT;

class VatCodeTest {

	@Test
	void values() {
		assertThat(VatCode.values()).containsExactly(VAT_00_PERCENT, VAT_06_PERCENT, VAT_12_PERCENT, VAT_25_PERCENT);
	}

	@ParameterizedTest
	@CsvSource({
		"00, VAT_00_PERCENT, 100", "06, VAT_06_PERCENT, 106", "12, VAT_12_PERCENT, 112", "25, VAT_25_PERCENT, 125"
	})
	void fromCodeAndAddVat(final String code, final VatCode expectedVatCode, final BigDecimal expectedAmount) {
		assertThat(VatCode.fromCode(code)).contains(expectedVatCode);
		assertThat(expectedVatCode.addVat(BigDecimal.valueOf(100))).isEqualByComparingTo(expectedAmount);
	}

	@Test
	void addVatDoesNotRound() {
		assertThat(VAT_25_PERCENT.addVat(new BigDecimal("376.38"))).isEqualByComparingTo("470.475");
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {
		"", "6", "99", "vatCode"
	})
	void fromCodeWithUnknownCode(final String code) {
		assertThat(VatCode.fromCode(code)).isEmpty();
	}
}
