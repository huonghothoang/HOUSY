package services;

import dao.BalancesDAO;
import dao.LedgersDAO;
import dao.TagsDAO;
import models.Balances;
import models.Ledgers;
import models.Tags;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class FinanceService {
    private BalancesDAO balancesDAO;
    private LedgersDAO ledgersDAO;
    private TagsDAO tagsDAO;

    public FinanceService() {
        this.balancesDAO = new BalancesDAO();
        this.ledgersDAO = new LedgersDAO();
        this.tagsDAO = new TagsDAO();
    }

    public BigDecimal getCurrentBudget(int houseId) {
        Balances balance = balancesDAO.selectByHouseId(houseId);
        return (balance != null) ? balance.getAmount() : BigDecimal.ZERO;
    }

    public boolean recordTransaction(Ledgers ledger, String type) {
        Balances balance = balancesDAO.selectByHouseId(ledger.getBalanceId());
        if (balance == null) return false;

        BigDecimal currentAmount = balance.getAmount();
        BigDecimal transAmount = ledger.getAmount();

        if (type.equalsIgnoreCase("expense")) {
            balance.setAmount(currentAmount.subtract(transAmount));
            ledger.setAmount(transAmount.negate());
        } else {
            balance.setAmount(currentAmount.add(transAmount));
        }

        ledger.setTime(new Timestamp(System.currentTimeMillis()));

        boolean updateBalance = balancesDAO.update(balance);
        boolean insertLedger = ledgersDAO.insert(ledger);

        return updateBalance && insertLedger;
    }

    public List<Ledgers> getRecentHistory(int houseId) {
        Balances balance = balancesDAO.selectByHouseId(houseId);
        if (balance != null) {
            return ledgersDAO.selectByBalanceId(balance.getBalanceId());
        }
        return new ArrayList<>();
    }

    public Map<String, BigDecimal> getExpenseStructure(int houseId) {
        return getStructureByType(houseId, true);
    }

    public Map<String, BigDecimal> getIncomeStructure(int houseId) {
        return getStructureByType(houseId, false);
    }

    private Map<String, BigDecimal> getStructureByType(int houseId, boolean isExpense) {
        Map<String, BigDecimal> stats = new HashMap<>();
        List<Ledgers> history = getRecentHistory(houseId);
        List<Tags> allTags = tagsDAO.selectAll();

        for (Ledgers l : history) {
            boolean condition = isExpense ? (l.getAmount().compareTo(BigDecimal.ZERO) < 0)
                    : (l.getAmount().compareTo(BigDecimal.ZERO) > 0);
            if (condition) {
                String tagName = allTags.stream()
                        .filter(t -> t.getTagId() == l.getTagId())
                        .map(Tags::getTagName)
                        .findFirst()
                        .orElse("Khác");

                BigDecimal amount = l.getAmount().abs();
                stats.put(tagName, stats.getOrDefault(tagName, BigDecimal.ZERO).add(amount));
            }
        }
        return stats;
    }

    public List<Tags> getCategoriesByFinType(String type) {
        List<Tags> allTags = tagsDAO.selectAll();
        if (type.equalsIgnoreCase("expense")) {
            return allTags.stream()
                    .filter(t -> t.getTagId() == 4 || t.getTagId() == 7 || t.getTagId() == 8 || t.getTagId() == 5)
                    .collect(Collectors.toList());
        } else {
            return allTags.stream()
                    .filter(t -> t.getTagId() == 10)
                    .collect(Collectors.toList());
        }
    }
}