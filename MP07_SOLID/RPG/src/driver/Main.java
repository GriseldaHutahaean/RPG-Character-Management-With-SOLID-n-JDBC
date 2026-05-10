package driver;

import model.*;
import database.*;
import java.util.*;


public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static ICharacterRepository repository;
    
    public static void main(String[] args) {
        // Setup (DIP: Depend on abstraction, not concrete implementation)
        DatabaseConnection dbConnection = new DatabaseConnection();
        repository = new SqliteRepository(dbConnection);
        
        menuUtama();
    }
    
    private static void menuUtama() {
        boolean running = true;
        while (running) {
            clearScreen();
            System.out.println("=== RPG Character Management ===");
            System.out.println("1. View Characters");
            System.out.println("2. Create New Character");
            System.out.println("3. Select Character to Act");
            System.out.println("4. Exit");
            System.out.print("Pilih menu: ");
            
            int pilihan = readInt();
            
            switch (pilihan) {
                case 1:
                    viewCharacters();
                    break;
                case 2:
                    createCharacter();
                    break;
                case 3:
                    selectCharacterToAct();
                    break;
                case 4:
                    running = false;
                    System.out.println("Bye!");
                    break;
                default:
                    System.out.println("Menu tidak valid!");
            }
            
            // SRP: Input pause handling - tunggu user menekan Enter sebelum menu ditampilkan ulang
            // Memberikan waktu untuk user membaca hasil aksi sebelum layar di-clear
            if (running && pilihan >= 1 && pilihan <= 3) {
                System.out.print("\n>>> Tekan Enter untuk kembali ke menu...");
                scanner.nextLine();  // PAUSE: Menunggu user input Enter
            }
        }
    }
    
    /**
     * SRP: Hanya bertanggung jawab menampilkan daftar karakter
     * DIP: Menggunakan repository interface untuk mendapat data
     */
    private static void viewCharacters() {
        System.out.println("\n=== Daftar Karakter ===");
        List<BaseCharacter> characters = repository.findAllCharacters();
        
        if (characters.isEmpty()) {
            System.out.println("Belum ada karakter!");
            return;
        }
        
        for (BaseCharacter c : characters) {
            System.out.printf("%d. %s (%s) - Lvl %d - HP: %d/%d%n",
                c.getId(), c.getName(), c.getCharacterClass(),
                c.getLevel(), c.getHealth(), c.getMaxHealth());
        }
    }
    
    private static void createCharacter() {
        System.out.println("\n=== Buat Karakter Baru ===");
        System.out.println("Pilih tipe karakter:");
        System.out.println("1. Knight (Physical Attacker)");
        System.out.println("2. Mage (Spell Caster + Healer)");
        System.out.println("3. Archer (Physical Attacker)");
        System.out.print("Pilih: ");
        
        int tipe = readInt();
        
        System.out.print("Masukkan nama karakter: ");
        String nama = scanner.nextLine();
        
        System.out.print("Masukkan health: ");
        int health = readInt();
        
        System.out.print("Masukkan level: ");
        int level = readInt();
        
        BaseCharacter character = null;
        
        // ISP & LSP: instance utk masing masing character
        switch (tipe) {
            case 1:
                character = new Warrior(nama, health, level);
                break;
            case 2:
                character = new Mage(nama, health, level);
                break;
            case 3:
                character = new Archer(nama, health, level);
                break;
            default:
                System.out.println("Tipe tidak valid!");
                return;
        }
        
        int id = repository.saveCharacter(character);
        
        if (id > 0) {
            System.out.println("[OK] Karakter berhasil dibuat dengan ID: " + id);
        } else {
            System.out.println("[ERROR] Gagal membuat karakter!");
        }
    }
    
    private static void selectCharacterToAct() {
        System.out.println("\n=== Pilih Karakter untuk Bertindak ===");
        viewCharacters();
        
        List<BaseCharacter> characters = repository.findAllCharacters();
        if (characters.isEmpty()) {
            System.out.println("Belum ada karakter!");
            return;
        }
        
        System.out.print("\nPilih ID karakter: ");
        int id = readInt();
        
        Optional<BaseCharacter> character = repository.findCharacterById(id);
        if (!character.isPresent()) {
            System.out.println("[ERROR] Karakter tidak ditemukan!");
            return;
        }
        
        menuAksiKarakter(character.get());
    }
    
    private static void menuAksiKarakter(BaseCharacter karakter) {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n=== " + karakter.getName() + " (HP: " + karakter.getHealth() + "/" + karakter.getMaxHealth() + ") ===");
            System.out.println("1. Attack");
            System.out.println("2. Cast Spell");
            System.out.println("3. Heal");
            System.out.println("4. Back");
            System.out.print("Pilih aksi: ");
            
            int pilihan = readInt();
            
            switch (pilihan) {
                case 1:
                    aksiBersalah(karakter);
                    break;
                case 2:
                    aksiCastSpell(karakter);
                    break;
                case 3:
                    aksiHeal(karakter);
                    break;
                case 4:
                    aktif = false;
                    break;
                default:
                    System.out.println("Aksi tidak valid!");
            }
        }
    }
    
    private static void aksiBersalah(BaseCharacter karakter) {
        if (!(karakter instanceof IPhysicalAttacker)) {
            System.out.println("[ERROR] Karakter ini tidak bisa menyerang!");
            return;
        }
        
        System.out.println("\n=== Daftar Target ===");
        List<BaseCharacter> characters = repository.findAllCharacters();
        for (BaseCharacter c : characters) {
            if (!c.getName().equals(karakter.getName())) {
                System.out.printf("%d. %s (HP: %d/%d)%n", 
                    c.getId(), c.getName(), c.getHealth(), c.getMaxHealth());
            }
        }
        
        System.out.print("Pilih target ID: ");
        int targetId = readInt();
        
        Optional<BaseCharacter> target = repository.findCharacterById(targetId);
        if (!target.isPresent()) {
            System.out.println("[ERROR] Target tidak ditemukan!");
            return;
        }
        
        IPhysicalAttacker attacker = (IPhysicalAttacker) karakter;
        attacker.attackTarget(target.get());
        System.out.println("[OK] " + karakter.getName() + " menyerang " + target.get().getName());
        System.out.println("    Damage: " + attacker.getAttackDamage());
        System.out.println("    " + target.get().getName() + " HP: " + target.get().getHealth());
        
        repository.updateCharacter(karakter);
        repository.updateCharacter(target.get());
    }
    
    private static void aksiCastSpell(BaseCharacter karakter) {
        if (!(karakter instanceof ISpellCaster)) {
            System.out.println("[ERROR] Karakter ini tidak bisa cast spell!");
            return;
        }
        
        System.out.println("\n=== Daftar Target ===");
        List<BaseCharacter> characters = repository.findAllCharacters();
        for (BaseCharacter c : characters) {
            if (!c.getName().equals(karakter.getName())) {
                System.out.printf("%d. %s (HP: %d/%d)%n", 
                    c.getId(), c.getName(), c.getHealth(), c.getMaxHealth());
            }
        }
        
        System.out.print("Pilih target ID: ");
        int targetId = readInt();
        
        Optional<BaseCharacter> target = repository.findCharacterById(targetId);
        if (!target.isPresent()) {
            System.out.println("[ERROR] Target tidak ditemukan!");
            return;
        }
        
        System.out.print("Nama spell: ");
        String spell = scanner.nextLine();
        
        ((ISpellCaster) karakter).castSpell(target.get(), spell);
        System.out.println("[OK] " + karakter.getName() + " cast " + spell + " to " + target.get().getName());
        System.out.println("    " + target.get().getName() + " HP: " + target.get().getHealth());
        
        repository.updateCharacter(karakter);
        repository.updateCharacter(target.get());
    }
    
    private static void aksiHeal(BaseCharacter karakter) {
        if (!(karakter instanceof IHealer)) {
            System.out.println("[ERROR] Karakter ini tidak bisa heal!");
            return;
        }
        
        System.out.println("\n=== Daftar Target ===");
        List<BaseCharacter> characters = repository.findAllCharacters();
        for (BaseCharacter c : characters) {
            System.out.printf("%d. %s (HP: %d/%d)%n", 
                c.getId(), c.getName(), c.getHealth(), c.getMaxHealth());
        }
        
        System.out.print("Pilih target ID untuk heal: ");
        int targetId = readInt();
        
        Optional<BaseCharacter> target = repository.findCharacterById(targetId);
        if (!target.isPresent()) {
            System.out.println("[ERROR] Target tidak ditemukan!");
            return;
        }
        
        ((IHealer) karakter).healTarget(target.get());
        int healAmount = ((IHealer) karakter).getHealAmount();
        System.out.println("[OK] " + karakter.getName() + " heal " + target.get().getName());
        System.out.println("    Healed: " + healAmount);
        System.out.println("    " + target.get().getName() + " HP: " + target.get().getHealth());
        
        repository.updateCharacter(karakter);
        repository.updateCharacter(target.get());
    }
    
    /**
     * SRP: Hanya bertanggung jawab parsing input integer dari user
     * Menangani error jika user input bukan angka
     * @return integer value atau -1 jika invalid input
     */
    private static int readInt() {
        try {
            // Membaca input dari user dan convert ke integer
            int value = Integer.parseInt(scanner.nextLine());
            return value;
        } catch (NumberFormatException e) {
            // Jika input bukan angka, return -1 sebagai indicator error
            return -1;
        }
    }
    
    /**
     * SRP: Hanya bertanggung jawab membersihkan layar terminal
     * Menggunakan ANSI escape code untuk clear screen di terminal Unix/Linux/Mac
     * Note: Di Windows Command Prompt mungkin tidak bekerja, gunakan clear atau cls
     */
    private static void clearScreen() {
        // \033[H = Move cursor to home (0,0)
        // \033[2J = Clear entire display
        System.out.print("\033[H\033[2J");
        System.out.flush();  // Flush output stream untuk immediate display
    }
}
