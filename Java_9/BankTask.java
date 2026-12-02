
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

class Account {
    private final int id;
    private long balance;

    public Account(int id, long balance) {
        this.id = id;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public long getBalance() {
        return balance;
    }

    public boolean withdraw(long amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }

    public void deposit(long amount) {
        balance += amount;
    }
}

class Bank {
    public void transfer(Account from, Account to, long amount) {
        if (from == to || amount <= 0) {
            return;
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = from.getId() < to.getId() ? to : from;

        synchronized (first) {
            synchronized (second) {
                if (from.withdraw(amount)) {
                    to.deposit(amount);
                }
            }
        }
    }
}

public class BankTask {
    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();
        Bank bank = new Bank();
        Account[] accounts = new Account[100];

        for (int i = 0; i < accounts.length; i++) {
            accounts[i] = new Account(i, random.nextInt(9001) + 1000);
        }

        long before = 0;
        for (Account account : accounts) {
            before += account.getBalance();
        }

        Thread[] threads = new Thread[3000];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = Thread.ofVirtual().start(() -> {
                ThreadLocalRandom r = ThreadLocalRandom.current();

                Account from = accounts[r.nextInt(accounts.length)];
                Account to = accounts[r.nextInt(accounts.length)];
                long amount = r.nextInt(1, 1001);

                bank.transfer(from, to, amount);
            });
        }

        for (Thread thread : threads) {
            thread.join();
        }

        long after = 0;
        boolean nonNegative = true;

        for (Account account : accounts) {
            after += account.getBalance();
            if (account.getBalance() < 0) {
                nonNegative = false;
            }
        }

        System.out.println("Рахунків: " + accounts.length);
        System.out.println("Потоків: " + threads.length);
        System.out.println("Сума до переказів: " + before);
        System.out.println("Сума після переказів: " + after);
        System.out.println("Суми збігаються: " + (before == after));
        System.out.println("Від'ємних балансів немає: " + nonNegative);
    }
}
