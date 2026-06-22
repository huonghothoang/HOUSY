package services;

import dao.*;
import models.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class DashboardService {
    private UsersDAO usersDAO;
    private ChoresDAO choresDAO;
    private LedgersDAO ledgersDAO;
    private BalancesDAO balancesDAO;
    private NotesDAO notesDAO;
    private DevicesDAO devicesDAO;

    public DashboardService() {
        this.usersDAO = new UsersDAO();
        this.choresDAO = new ChoresDAO();
        this.ledgersDAO = new LedgersDAO();
        this.balancesDAO = new BalancesDAO();
        this.notesDAO = new NotesDAO();
        this.devicesDAO = new DevicesDAO();
    }

    public int getTotalFamilyMembers(int houseId) {
        return usersDAO.selectByHouseId(houseId).size();
    }
    public long getAtHomeCount(int houseId) {
        return usersDAO.selectByHouseId(houseId).stream()
                .filter(u -> u.getTagId() == 17 || u.getTagId() == 22)
                .count();
    }

    public long getPendingChoresCount(int houseId) {
        List<Integer> memberIds = usersDAO.selectByHouseId(houseId).stream()
                .map(Users::getUserId)
                .collect(Collectors.toList());

        return choresDAO.selectAll().stream()
                .filter(c -> memberIds.contains(c.getReceiverId()) && !c.getStatus().equals("Hoàn thành"))
                .count();
    }

    public BigDecimal getTodayExpense(int houseId) {
        Balances b = balancesDAO.selectByHouseId(houseId);
        if (b == null) return BigDecimal.ZERO;

        LocalDate today = LocalDate.now();
        return ledgersDAO.selectByBalanceId(b.getBalanceId()).stream()
                .filter(l -> l.getTime() != null && l.getTime().toLocalDateTime().toLocalDate().equals(today))
                .filter(l -> l.getAmount().compareTo(BigDecimal.ZERO) < 0)
                .map(l -> l.getAmount().abs())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Notes> getNotesByDate(int houseId, LocalDate date) {
        List<Integer> memberIds = usersDAO.selectByHouseId(houseId).stream()
                .map(Users::getUserId)
                .collect(Collectors.toList());

        return notesDAO.selectAll().stream()
                .filter(n -> memberIds.contains(n.getUserId()))
                .filter(n -> n.getSendAt() != null && n.getSendAt().toLocalDateTime().toLocalDate().equals(date))
                .sorted((n1, n2) -> n2.getSendAt().compareTo(n1.getSendAt()))
                .collect(Collectors.toList());
    }

    public boolean postNote(Notes note) {
        note.setSendAt(new Timestamp(System.currentTimeMillis()));
        return notesDAO.insert(note);
    }

    public List<String> getSystemAlerts(int houseId) {
        List<String> alerts = new ArrayList<>();

        List<Integer> memberIds = usersDAO.selectByHouseId(houseId).stream()
                .map(Users::getUserId)
                .collect(Collectors.toList());

        Balances b = balancesDAO.selectByHouseId(houseId);
        if (b != null) {
            List<Ledgers> history = ledgersDAO.selectByBalanceId(b.getBalanceId());
            LocalDate today = LocalDate.now();

            BigDecimal dayExp = history.stream()
                    .filter(l -> l.getTime() != null && l.getTime().toLocalDateTime().toLocalDate().equals(today))
                    .filter(l -> l.getAmount().compareTo(BigDecimal.ZERO) < 0)
                    .map(l -> l.getAmount().abs())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal monthExp = history.stream()
                    .filter(l -> l.getTime() != null &&
                            l.getTime().toLocalDateTime().getMonth() == today.getMonth() &&
                            l.getTime().toLocalDateTime().getYear() == today.getYear())
                    .filter(l -> l.getAmount().compareTo(BigDecimal.ZERO) < 0)
                    .map(l -> l.getAmount().abs())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (dayExp.compareTo(new BigDecimal("5000000")) > 0) {
                alerts.add(LanguageManager.get("dashboard.finance.high") + String.format("%,d", dayExp.longValue()) + " VND)!");
            }
            if (monthExp.compareTo(new BigDecimal("30000000")) > 0) {
                alerts.add(LanguageManager.get("dashboard.finance.exceeded") + String.format("%,d", monthExp.longValue()) + " VND)!");
            }
        }

        long brokenCount = devicesDAO.selectAll().stream()
                .filter(d -> d.getHouseId() == houseId && (d.getTagId() == 8 || d.getTagId() == 7))
                .count();
        if (brokenCount > 0) {
            alerts.add(LanguageManager.get("dashboard.device") + brokenCount + LanguageManager.get("dashboard.device.detail"));
        }

        Timestamp now = new Timestamp(System.currentTimeMillis());
        long overdue = choresDAO.selectAll().stream()
                .filter(c -> memberIds.contains(c.getReceiverId()))
                .filter(c -> !c.getStatus().equalsIgnoreCase("Hoàn thành"))
                .filter(c -> c.getFinishAt() != null && c.getFinishAt().before(now))
                .count();

        if (overdue > 0) {
            alerts.add(LanguageManager.get("dashboard.task") + overdue + LanguageManager.get("dashboard.task.detail"));
        }

        return alerts;
    }
}