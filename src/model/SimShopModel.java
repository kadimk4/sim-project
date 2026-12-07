package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class SimShopModel {

    public static final LocalDate STUDY_DATE = LocalDate.of(2026, 12, 3);
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Map<String, Integer> TARIFF_PRICES = Map.of(
            "Старт", 300,
            "Оптимум", 500,
            "Безлим", 900,
            "Премиум", 1500
    );

    private final List<SimSale> sales = new ArrayList<>();

    public SimShopModel() {
        loadInitialData();
    }

    private void loadInitialData() {
        var initialRows = List.of(
                "03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим",
                "03.12.2026; Иван Петров; 4512; 234567; 450-002; +79121234568; Старт",
                "03.12.2026; Ольга Иванова; 4513; 345678; 450-003; +79031112233; Оптимум",
                "01.12.2026; Пётр Соколов; 4513; 456789; 450-004; +79031112234; Премиум",
                "28.11.2026; Мария Лебедева; 4514; 567890; 450-005; +79129998877; Безлим",
                "27.11.2026; Дмитрий Ким; 4514; 678901; 450-006; +79035556677; Старт",
                "20.11.2026; Сергей Волков; 4515; 789012; 450-007; +79261112233; Оптимум",
                "15.10.2026; Елена Морозова; 4515; 890123; 450-008; +79261112234; Безлим",
                "05.03.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234569; Премиум",
                "12.12.2025; Иван Петров; 4512; 234567; 450-002; +79121234570; Старт",
                "02.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112233; Оптимум",
                "03.12.2026; Артём Новиков; 4516; 901234; 450-009; +79811112234; Безлим"
        );

        for (var row : initialRows) {
            var parts = row.split(";");
            var date = LocalDate.parse(parts[0].trim(), DATE_FORMATTER);
            var fullName = parts[1].trim();
            var series = parts[2].trim();
            var number = parts[3].trim();
            var code = parts[4].trim();
            var phone = parts[5].trim();
            var tariff = parts[6].trim();
            sales.add(new SimSale(date, fullName, series, number, code, phone, tariff, TARIFF_PRICES.get(tariff)));
        }
    }

    public int totalCount() {
        return sales.size();
    }

    public List<SimSale> filtered(String tariff, String nameQuery) {
        var normalizedTariff = tariff == null ? "Все" : tariff.trim();
        var normalizedQuery = nameQuery == null ? "" : nameQuery.trim().toLowerCase(Locale.ROOT);

        return sales.stream()
                .filter(s -> normalizedTariff.equals("Все") || normalizedTariff.isEmpty() || s.tariff().equals(normalizedTariff))
                .filter(s -> normalizedQuery.isEmpty() || s.fullName().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .toList();
    }

    public String tryAdd(String fullName, String series, String number,
                         String code, String phone, String dateText, String tariff) {
        if (!Validators.isValidFullName(fullName)) {
            return "ФИО: минимум два слова, только буквы и дефис";
        }
        if (!Validators.isValidPassportSeries(series)) {
            return "Серия паспорта: ровно 4 цифры";
        }
        if (!Validators.isValidPassportNumber(number)) {
            return "Номер паспорта: ровно 6 цифр";
        }
        if (!Validators.isValidDepartmentCode(code)) {
            return "Код подразделения: формат XXX-XXX";
        }
        if (!Validators.isValidPhone(phone)) {
            return "Телефон: начинается с +7 и далее ровно 10 цифр";
        }
        var cleanPhone = phone.trim();
        boolean phoneExists = sales.stream().anyMatch(s -> s.phone().equals(cleanPhone));
        if (phoneExists) {
            return "Телефон: номер " + cleanPhone + " уже есть в журнале";
        }
        if (!Validators.isValidDate(dateText)) {
            return "Дата оформления: формат ДД.ММ.ГГГГ и существующая дата";
        }
        if (tariff == null || !TARIFF_PRICES.containsKey(tariff.trim())) {
            return "Тариф: выберите один из доступных тарифов";
        }

        var cleanTariff = tariff.trim();
        var date = LocalDate.parse(dateText.trim(), DATE_FORMATTER);
        sales.add(new SimSale(
                date,
                fullName.trim().replaceAll("\\s+", " "),
                series.trim(),
                number.trim(),
                code.trim(),
                cleanPhone,
                cleanTariff,
                TARIFF_PRICES.get(cleanTariff)
        ));
        return null;
    }

    public int countPeriod(List<SimSale> list, String period) {
        if (list == null || list.isEmpty() || period == null) {
            return 0;
        }
        var weekStart = STUDY_DATE.minusDays(6);
        return (int) list.stream()
                .filter(s -> switch (period) {
                    case "День" -> s.date().equals(STUDY_DATE);
                    case "Неделя" -> !s.date().isBefore(weekStart) && !s.date().isAfter(STUDY_DATE);
                    case "Месяц" -> s.date().getYear() == STUDY_DATE.getYear()
                            && s.date().getMonthValue() == STUDY_DATE.getMonthValue();
                    case "Год" -> s.date().getYear() == STUDY_DATE.getYear();
                    default -> false;
                })
                .count();
    }

    public int revenue(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return list.stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return "—";
        }
        return String.format(Locale.US, "%.2f", (double) revenue(list) / list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        if (list == null || list.isEmpty() || tariff == null) {
            return 0;
        }
        return list.stream()
                .filter(s -> s.tariff().equals(tariff))
                .mapToInt(SimSale::price)
                .sum();
    }

    public List<String> top3(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        return list.stream()
                .collect(Collectors.groupingBy(SimSale::tariff, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Comparator
                        .comparingLong(Map.Entry<String, Long>::getValue)
                        .reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(3)
                .map(e -> e.getKey() + " — " + e.getValue())
                .toList();
    }

    public int uniqueClients(List<SimSale> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        return (int) list.stream()
                .map(s -> s.passportSeries() + ":" + s.passportNumber())
                .distinct()
                .count();
    }
}
