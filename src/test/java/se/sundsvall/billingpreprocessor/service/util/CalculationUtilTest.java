package se.sundsvall.billingpreprocessor.service.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.sundsvall.billingpreprocessor.api.model.InvoiceRow;
import se.sundsvall.billingpreprocessor.integration.db.model.BillingRecordEntity;
import se.sundsvall.billingpreprocessor.integration.db.model.InvoiceEntity;
import se.sundsvall.billingpreprocessor.integration.db.model.InvoiceRowEntity;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static se.sundsvall.billingpreprocessor.service.util.CalculationUtil.calculateTotalAmount;
import static se.sundsvall.billingpreprocessor.service.util.CalculationUtil.calculateTotalInvoiceAmount;
import static se.sundsvall.billingpreprocessor.service.util.CalculationUtil.calculateTotalInvoiceRowAmount;

class CalculationUtilTest {
	private BigDecimal costPerUnit;
	private BigDecimal quantity;
	private BigDecimal rowAmount;

	@BeforeEach
	void initialize() {
		costPerUnit = BigDecimal.valueOf(new Random().nextDouble());
		quantity = BigDecimal.valueOf(new Random().nextInt(1, 100));
		rowAmount = BigDecimal.valueOf(new Random().nextInt(1, 100));
	}

	@Test
	void testCalculateTotalInvoiceAmountWithNull() {
		assertThat(calculateTotalInvoiceAmount(null)).isZero();
	}

	@Test
	void testCalculateTotalInvoiceAmountWithEmptyInvoice() {
		assertThat(calculateTotalInvoiceAmount(InvoiceEntity.create())).isZero();
	}

	@Test
	void testCalculateTotalInvoiceAmountWithInvoiceWithEmptyInvoiceRowList() {
		assertThat(calculateTotalInvoiceAmount(InvoiceEntity.create().withInvoiceRows(emptyList()))).isZero();
	}

	@Test
	void testCalculateTotalInvoiceAmountWithInvoiceWithRowList() {
		assertThat(calculateTotalInvoiceAmount(InvoiceEntity.create().withInvoiceRows(createRows(false)))).isEqualTo(costPerUnit.multiply(quantity).multiply(rowAmount));
	}

	@Test
	void testCalculateTotalInvoiceAmountWithInvoiceWithRowListContainingNullSum() {
		final var rows = createRows(true);
		final var totalAmount = rows.stream()
			.filter(row -> row.getTotalAmount() != null)
			.map(InvoiceRowEntity::getTotalAmount)
			.reduce(BigDecimal.ZERO, BigDecimal::add);

		assertThat(calculateTotalInvoiceAmount(InvoiceEntity.create().withInvoiceRows(createRows(true)))).isEqualTo(totalAmount);
	}

	@Test
	void testCalculateTotalInvoiceRowAmountWithNull() {
		assertThat(calculateTotalInvoiceRowAmount(null)).isNull();
	}

	@Test
	void testCalculateTotalInvoiceRowAmountWithEmptyRow() {
		assertThat(calculateTotalInvoiceRowAmount(InvoiceRow.create())).isNull();
	}

	@Test
	void testCalculateTotalInvoiceRowAmountWithEmptyAmount() {
		assertThat(calculateTotalInvoiceRowAmount(InvoiceRow.create().withQuantity(quantity))).isNull();
	}

	@Test
	void testCalculateTotalInvoiceRowAmountWithEmptyQuantity() {
		assertThat(calculateTotalInvoiceRowAmount(InvoiceRow.create().withCostPerUnit(costPerUnit))).isNull();
	}

	@Test
	void testCalculateTotalInvoiceRowAmount() {
		assertThat(calculateTotalInvoiceRowAmount(InvoiceRow.create().withCostPerUnit(costPerUnit).withQuantity(quantity))).isEqualTo(costPerUnit.multiply(quantity));
	}

	private List<InvoiceRowEntity> createRows(boolean noTotalAmount) {
		final var rows = new ArrayList<InvoiceRowEntity>();

		for (var i = 0; i < rowAmount.intValue(); i++) {
			rows.add(InvoiceRowEntity.create().withTotalAmount(noTotalAmount && i % 2 == 0 ? null : costPerUnit.multiply(quantity)));
		}

		return rows;
	}

	@Test
	void testCalculateTotalAmountWithSingleBillingRecord() {
		final var billingRecords = List.of(
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()
					.withInvoiceRows(
						List.of(
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(100)),
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(200))))));

		assertThat(calculateTotalAmount(billingRecords)).isEqualByComparingTo(BigDecimal.valueOf(300));
	}

	@Test
	void testCalculateTotalAmountWithMultipleBillingRecords() {
		final var billingRecords = List.of(
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()
					.withInvoiceRows(
						List.of(
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(100)),
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(200))))),
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()
					.withInvoiceRows(
						List.of(
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(300)),
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(400)),
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(500))))));

		assertThat(calculateTotalAmount(billingRecords)).isEqualByComparingTo(BigDecimal.valueOf(1500));
	}

	@Test
	void testCalculateTotalAmountWithEmptyBilling() {
		final var billingRecords = List.of(
			BillingRecordEntity.create());

		assertThat(calculateTotalAmount(billingRecords)).isEqualByComparingTo(BigDecimal.valueOf(0));
	}

	@Test
	void testCalculateTotalAmountWithEmptyInvoice() {
		final var billingRecords = List.of(
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()));

		assertThat(calculateTotalAmount(billingRecords)).isEqualByComparingTo(BigDecimal.valueOf(0));
	}

	@Test
	void testCalculateTotalAmountWithSomeEmptyInvoices() {
		final var billingRecords = List.of(
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()
					.withInvoiceRows(
						List.of(
							InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(125))))),
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()));

		assertThat(calculateTotalAmount(billingRecords)).isEqualByComparingTo(BigDecimal.valueOf(125));
	}

	@Test
	void testCalculateTotalAmountWithEmptyInvoiceRowAmounts() {
		final var billingRecords = List.of(
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()
					.withInvoiceRows(List.of(
						InvoiceRowEntity.create(),
						InvoiceRowEntity.create()))));

		assertThat(calculateTotalAmount(billingRecords)).isEqualByComparingTo(BigDecimal.valueOf(0));
	}

	@Test
	void testCalculateTotalAmountWithSomeInvoiceRowAmounts() {
		final var billingRecords = List.of(
			BillingRecordEntity.create()
				.withInvoice(InvoiceEntity.create()
					.withInvoiceRows(List.of(
						InvoiceRowEntity.create(),
						InvoiceRowEntity.create()
							.withTotalAmount(BigDecimal.valueOf(200))))));

		assertThat(calculateTotalAmount(billingRecords)).isEqualByComparingTo(BigDecimal.valueOf(200));
	}

	@Test
	void testCalculateTotalAmountWithEmptyList() {
		assertThat(calculateTotalAmount(emptyList())).isEqualByComparingTo(BigDecimal.valueOf(0));
	}

	@Test
	void testCalculateTotalAmountWithNullList() {
		assertThat(calculateTotalAmount(null)).isEqualByComparingTo(BigDecimal.valueOf(0));
	}

	@Test
	void testCalculateTotalAmountIncludesVat() {
		assertThat(calculateTotalAmount(createBillingRecords("00", "06", "12", "25"))).isEqualByComparingTo("443");
	}

	@Test
	void testCalculateTotalAmountWithoutVatCode() {
		assertThat(calculateTotalAmount(createBillingRecords((String) null))).isEqualByComparingTo("100");
	}

	@Test
	void testCalculateTotalAmountWithUnknownVatCodeDoesNotThrow() {
		assertThat(calculateTotalAmount(createBillingRecords("99"))).isEqualByComparingTo("100");
	}

	private static List<BillingRecordEntity> createBillingRecords(final String... vatCodes) {
		final var rows = Arrays.stream(vatCodes)
			.map(vatCode -> InvoiceRowEntity.create().withTotalAmount(BigDecimal.valueOf(100)).withVatCode(vatCode))
			.toList();

		return List.of(BillingRecordEntity.create().withInvoice(InvoiceEntity.create().withInvoiceRows(rows)));
	}
}
