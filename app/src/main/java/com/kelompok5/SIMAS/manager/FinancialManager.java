package com.kelompok5.SIMAS.manager;

import com.kelompok5.SIMAS.model.Category;
import com.kelompok5.SIMAS.model.Transaction;
import com.kelompok5.SIMAS.model.Wallet;
import com.kelompok5.SIMAS.structure.CategoryMap;
import com.kelompok5.SIMAS.structure.DoublyLinkedList;
import com.kelompok5.SIMAS.structure.TransactionBST;
import com.kelompok5.SIMAS.structure.TransactionSorter;
import com.kelompok5.SIMAS.structure.TransactionStack;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinancialManager {
    private static FinancialManager instance;

    private DoublyLinkedList transactionList;
    private TransactionStack undoStack;
    private CategoryMap categoryMap;
    private TransactionBST bst;
    private HashMap<String, Wallet> wallets;
    private List<Category> categories;
    private String activeWalletId;

    private FinancialManager() {
        this.transactionList = new DoublyLinkedList();
        this.undoStack = new TransactionStack(100);
        this.categoryMap = new CategoryMap();
        this.bst = new TransactionBST();
        this.wallets = new HashMap<>();
        this.categories = new ArrayList<>();
        this.activeWalletId = "default";

        // Default categories as per image
        categories.add(new Category("Food & Beverage", "🍔"));
        categories.add(new Category("Transport", "🚕"));
        categories.add(new Category("Shopping", "🛍️"));
        categories.add(new Category("Groceries", "🛒"));
        categories.add(new Category("Entertainment", "▶️"));
        categories.add(new Category("Bills & Utilities", "📄"));
        categories.add(new Category("Health & Fitness", "💊"));
        categories.add(new Category("Education", "🎓"));
        categories.add(new Category("Travel", "✈️"));
        categories.add(new Category("Other", "🟢"));

        // Default wallet
        wallets.put("default", new Wallet("default", "Kas Tunai", "💵", 0));
    }

    public static FinancialManager getInstance() {
        if (instance == null) {
            instance = new FinancialManager();
        }
        return instance;
    }

    // Category methods
    public List<Category> getCategories() {
        return categories;
    }

    public void addCategory(Category category) {
        categories.add(0, category); // Add to top
    }

    // Wallet methods
    public void addWallet(Wallet wallet) {
        wallets.put(wallet.getId(), wallet);
    }

    public void setActiveWallet(String walletId) {
        if (wallets.containsKey(walletId)) {
            this.activeWalletId = walletId;
        }
    }

    public String getActiveWalletId() { return activeWalletId; }

    public List<Wallet> getAllWallets() {
        return new ArrayList<>(wallets.values());
    }

    public Wallet getWallet(String id) {
        return wallets.get(id);
    }

    public void removeWallet(String id) {
        if (!id.equals("default")) {
            wallets.remove(id);
        }
    }

    // Transaction methods
    public void addTransaction(Transaction t) {
        t.setWalletId(activeWalletId);
        transactionList.addFirst(t);
        undoStack.push(t);
        if (t.getTipe().equals("PENGELUARAN")) {
            categoryMap.update(t.getKategori(), t.getNominal());
        }
        bst.insert(t);
    }

    public Transaction undoLast() {
        Transaction t = undoStack.pop();
        if (t != null) {
            transactionList.removeById(t.getId());
            bst.removeTransaction(t.getId());
            if (t.getTipe().equals("PENGELUARAN")) {
                categoryMap.reduce(t.getKategori(), t.getNominal());
            }
        }
        return t;
    }

    public void updateTransaction(String id, String judul, double nominal, String kategori, String tipe, LocalDate tanggal, String keterangan) {
        List<Transaction> list = getAllTransactions();
        for (Transaction t : list) {
            if (t.getId().equals(id)) {
                if (t.getTipe().equals("PENGELUARAN")) {
                    categoryMap.reduce(t.getKategori(), t.getNominal());
                }
                t.setJudul(judul);
                t.setNominal(nominal);
                t.setKategori(kategori);
                t.setTipe(tipe);
                t.setTanggal(tanggal);
                t.setKeterangan(keterangan);
                if (tipe.equals("PENGELUARAN")) {
                    categoryMap.update(kategori, nominal);
                }
                break;
            }
        }
    }

    public List<Transaction> getAllTransactions() {
        return transactionList.getAll();
    }

    public List<Transaction> getTransactionsByWallet(String walletId) {
        List<Transaction> all = transactionList.getAll();
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : all) {
            if (t.getWalletId().equals(walletId)) {
                result.add(t);
            }
        }
        return result;
    }

    public List<Transaction> getSortedByNominal(boolean ascending) {
        List<Transaction> list = transactionList.getAll();
        TransactionSorter.sortByNominal(list, ascending);
        return list;
    }

    public List<Transaction> getSortedByTanggal(boolean ascending) {
        List<Transaction> list = transactionList.getAll();
        TransactionSorter.sortByTanggal(list, ascending);
        return list;
    }

    public List<Transaction> getSortedByKategori(boolean ascending) {
        List<Transaction> list = transactionList.getAll();
        TransactionSorter.sortByKategori(list, ascending);
        return list;
    }

    public List<Transaction> getByDateRange(LocalDate from, LocalDate to) {
        return bst.findByRange(from, to);
    }

    public List<Transaction> getByMonth(int year, int month) {
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
        return bst.findByRange(from, to);
    }

    public Map<String, Double> getCategoryTotals() {
        return categoryMap.getAll();
    }

    public void setBudgetLimit(String kategori, double limit) {
        categoryMap.setLimit(kategori, limit);
    }

    public boolean isNearLimit(String kategori) {
        return categoryMap.isNearLimit(kategori);
    }

    public boolean isOverLimit(String kategori) {
        return categoryMap.isOverLimit(kategori);
    }

    public Map<String, Double> getAllLimits() {
        return categoryMap.getAllLimits();
    }

    public double getTotalPemasukan() {
        double total = 0;
        for (Transaction t : transactionList.getAll()) {
            if (t.getTipe().equals("PEMASUKAN")) total += t.getNominal();
        }
        return total;
    }

    public double getTotalPengeluaran() {
        double total = 0;
        for (Transaction t : transactionList.getAll()) {
            if (t.getTipe().equals("PENGELUARAN")) total += t.getNominal();
        }
        return total;
    }

    public double getSaldo() {
        return getTotalPemasukan() - getTotalPengeluaran();
    }

    public double getTotalPemasukanByMonth(int year, int month) {
        double total = 0;
        for (Transaction t : getByMonth(year, month)) {
            if (t.getTipe().equals("PEMASUKAN")) total += t.getNominal();
        }
        return total;
    }

    public double getTotalPengeluaranByMonth(int year, int month) {
        double total = 0;
        for (Transaction t : getByMonth(year, month)) {
            if (t.getTipe().equals("PENGELUARAN")) total += t.getNominal();
        }
        return total;
    }

    public void resetAllData() {
        transactionList = new DoublyLinkedList();
        undoStack = new TransactionStack(100);
        categoryMap = new CategoryMap();
        bst = new TransactionBST();
        wallets.clear();
        wallets.put("default", new Wallet("default", "Kas Tunai", "💵", 0));
        activeWalletId = "default";
    }
}