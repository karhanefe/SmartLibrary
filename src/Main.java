import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        // Uygulama açılırken tabloları oluşturalım
        Database.createTables();

        BookRepository bookRepo = new BookRepository();
        StudentRepository studentRepo = new StudentRepository();
        LoanRepository loanRepo = new LoanRepository();

        Scanner scanner = new Scanner(System.in);

        int choice = -1;

        while (choice != 0) {
            printMenu();
            System.out.print("Seçiminiz: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Lütfen sayı giriniz.");
                choice = -1;
            }

            switch (choice) {
                case 1:
                    addBook(scanner, bookRepo);
                    break;
                case 2:
                    listBooks(bookRepo);
                    break;
                case 3:
                    addStudent(scanner, studentRepo);
                    break;
                case 4:
                    listStudents(studentRepo);
                    break;
                case 5:
                    lendBook(scanner, bookRepo, studentRepo, loanRepo);
                    break;
                case 6:
                    listLoans(loanRepo);
                    break;
                case 7:
                    returnBook(scanner, loanRepo);
                    break;
                case 0:
                    System.out.println("Programdan çıkılıyor...");
                    break;
                default:
                    System.out.println("Geçersiz seçim!");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== SmartLibrary Menüsü =====");
        System.out.println("1 - Kitap Ekle");
        System.out.println("2 - Kitapları Listele");
        System.out.println("3 - Öğrenci Ekle");
        System.out.println("4 - Öğrencileri Listele");
        System.out.println("5 - Kitap Ödünç Ver");
        System.out.println("6 - Ödünç Listesini Görüntüle");
        System.out.println("7 - Kitap Geri Teslim Al");
        System.out.println("0 - Çıkış");
        System.out.println("===============================");
    }

    private static void addBook(Scanner scanner, BookRepository repo) {
        System.out.print("Kitap adı: ");
        String title = scanner.nextLine();

        System.out.print("Yazar: ");
        String author = scanner.nextLine();

        System.out.print("Yıl: ");
        int year;
        try {
            year = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Yıl sayısal olmalı.");
            return;
        }

        Book book = new Book(title, author, year);
        repo.add(book);
        System.out.println("Kitap eklendi.");
    }

    private static void listBooks(BookRepository repo) {
        List<Book> books = repo.getAll();
        System.out.println("--- Kitaplar ---");
        if (books.isEmpty()) {
            System.out.println("Kayıtlı kitap yok.");
        } else {
            for (Book b : books) {
                System.out.println(b);
            }
        }
    }

    private static void addStudent(Scanner scanner, StudentRepository repo) {
        System.out.print("Öğrenci adı: ");
        String name = scanner.nextLine();

        System.out.print("Bölüm: ");
        String department = scanner.nextLine();

        Student student = new Student(name, department);
        repo.add(student);
        System.out.println("Öğrenci eklendi.");
    }

    private static void listStudents(StudentRepository repo) {
        List<Student> students = repo.getAll();
        System.out.println("--- Öğrenciler ---");
        if (students.isEmpty()) {
            System.out.println("Kayıtlı öğrenci yok.");
        } else {
            for (Student s : students) {
                System.out.println(s);
            }
        }
    }

    private static void lendBook(Scanner scanner,
                                 BookRepository bookRepo,
                                 StudentRepository studentRepo,
                                 LoanRepository loanRepo) {

        System.out.print("Öğrenci ID: ");
        int studentId;
        try {
            studentId = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Geçersiz öğrenci ID!");
            return;
        }

        Student student = studentRepo.getById(studentId);
        if (student == null) {
            System.out.println("Bu ID'ye ait öğrenci bulunamadı.");
            return;
        }

        System.out.print("Kitap ID: ");
        int bookId;
        try {
            bookId = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Geçersiz kitap ID!");
            return;
        }

        Book book = bookRepo.getById(bookId);
        if (book == null) {
            System.out.println("Bu ID'ye ait kitap bulunamadı.");
            return;
        }

        if (loanRepo.isBookOnLoan(bookId)) {
            System.out.println("Bu kitap şu anda zaten ödünçte.");
            return;
        }

        System.out.print("Ödünç alınan tarih (örn: 2025-11-24): ");
        String date = scanner.nextLine();
        if (date == null || date.trim().isEmpty()) {
            System.out.println("Tarih boş olamaz.");
            return;
        }

        Loan loan = new Loan(bookId, studentId, date);
        loanRepo.add(loan);
        System.out.println("Ödünç işlemi kaydedildi.");
    }

    private static void listLoans(LoanRepository repo) {
        List<Loan> loans = repo.getAll();
        System.out.println("--- Ödünç Kayıtları ---");
        if (loans.isEmpty()) {
            System.out.println("Kayıtlı ödünç işlemi yok.");
        } else {
            for (Loan l : loans) {
                System.out.println(l);
            }
        }
    }

    private static void returnBook(Scanner scanner, LoanRepository repo) {
        System.out.print("İade edilecek ödünç (loan) ID: ");
        int loanId;
        try {
            loanId = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Geçersiz loan ID!");
            return;
        }

        System.out.print("İade tarihi (örn: 2025-11-25): ");
        String dateReturned = scanner.nextLine();
        if (dateReturned == null || dateReturned.trim().isEmpty()) {
            System.out.println("Tarih boş olamaz.");
            return;
        }

        repo.returnBook(loanId, dateReturned);
        System.out.println("Kitap iade edildi olarak işaretlendi.");
    }
}
