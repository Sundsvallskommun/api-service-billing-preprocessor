package se.sundsvall.billingpreprocessor.service.util;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

public enum VatCode {
	VAT_00_PERCENT("00", BigDecimal.ZERO),
	VAT_06_PERCENT("06", new BigDecimal("0.06")),
	VAT_12_PERCENT("12", new BigDecimal("0.12")),
	VAT_25_PERCENT("25", new BigDecimal("0.25"));

	private final String code;
	private final BigDecimal rate;

	VatCode(final String code, final BigDecimal rate) {
		this.code = code;
		this.rate = rate;
	}

	/**
	 * Method for finding the vat code that matches the provided code
	 *
	 * @param  code the code to find a match for, e.g. "25"
	 * @return      the matching vat code, or empty if the code is null or unknown
	 */
	public static Optional<VatCode> fromCode(final String code) {
		return Arrays.stream(values())
			.filter(vatCode -> vatCode.code.equals(code))
			.findFirst();
	}

	/**
	 * Method for adding vat to an amount. The result is not rounded.
	 *
	 * @param  amount the amount excluding vat
	 * @return        the amount including vat
	 */
	public BigDecimal addVat(final BigDecimal amount) {
		return amount.multiply(BigDecimal.ONE.add(rate));
	}
}
