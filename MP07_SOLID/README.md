# 🎮 RPG Character Management System - SOLID Principles

Sistem manajemen karakter RPG berbasis Java yang menerapkan **seluruh prinsip SOLID** dengan ketat untuk mendemonstrasikan best practices dalam desain software professional. Aplikasi ini mengintegrasikan **Java JDBC** dengan database **SQLite** menggunakan pola **Repository Pattern** untuk persistence layer yang fleksibel.

---

## 📌 Analisis Mendalam: Prinsip SOLID yang Diterapkan

Proyek ini mengintegrasikan lima pilar utama desain software modern dengan implementasi yang **solid** (🎯 pun intended):

---

### 1. **S - Single Responsibility Principle (SRP)** ✅
**Prinsip:** Setiap kelas harus memiliki **satu tanggung jawab utama** dan satu alasan untuk berubah.

#### Implementasi dalam Proyek:
```java
// ✅ BAIK: Setiap kelas punya tanggung jawab tunggal
- Warrior.java         → Hanya handle logic prajurit & attack damage calculation
- Mage.java           → Hanya handle logic penyihir, spell management & mana
- DatabaseConnection  → Hanya menangani JDBC connection ke database
- SqliteRepository    → Hanya menangani operasi CRUD/persistence layer
- Main.java           → Hanya orchestration dan entry point
```

**Keuntungan:**
- 📌 Mudah di-debug (error terlokalisir di kelas tertentu)
- 📌 Mudah di-test (unit test fokus pada satu tanggung jawab)
- 📌 Mudah di-maintain dan di-extend (perubahan tidak mempengaruhi kelas lain)

---

### 2. **O - Open/Closed Principle (OCP)** ✅
**Prinsip:** Kelas harus **terbuka untuk extension** (penambahan fitur baru) tapi **tertutup untuk modifikasi** (tidak perlu ubah existing code).

#### Implementasi dalam Proyek:
```java
// ✅ BAIK: Inheritance hierarchy yang fleksibel
public abstract class BaseCharacter {
    // Base behavior untuk semua karakter
}

public class Warrior extends BaseCharacter { }
public class Mage extends BaseCharacter { }
public class Archer extends BaseCharacter { }
public class Thief extends BaseCharacter { }

// Menambah karakter baru? Cukup extend BaseCharacter tanpa ubah existing code!
```

**Keuntungan:**
- ✨ Mudah menambah tipe karakter baru (Paladin, Necromancer, dll)
- ✨ Tidak perlu modifikasi `BaseCharacter` untuk fitur baru
- ✨ Risiko bug di-minimize karena existing code tetap utuh

---

### 3. **L - Liskov Substitution Principle (LSP)** ✅
**Prinsip:** Subclass dapat **menggantikan parent class** tanpa merusak program (polymorphism yang aman).

#### Implementasi dalam Proyek:
```java
// ✅ BAIK: Substitution polymorphism
BaseCharacter character = new Warrior("Aragorn", 150, 10);
character.takeDamage(50);
character.heal(30);

// Bisa diganti dengan tipe lain tanpa ubah code:
character = new Mage("Gandalf", 80, 12);
character = new Archer("Legolas", 100, 11);

// Semua berjalan dengan baik karena behavior konsisten!
```

**Keuntungan:**
- 🔄 Code lebih fleksibel dan reusable
- 🔄 Mudah di-test dengan polymorphism
- 🔄 Contract antara parent-child class terjaga

---

### 4. **I - Interface Segregation Principle (ISP)** ✅ **⭐ TERBAIK DALAM PROYEK**
**Prinsip:** Client hanya boleh depend pada **interface yang benar-benar dibutuhkan**, bukan interface "fat" yang force implement method tidak perlu.

#### Implementasi dalam Proyek:
```java
// ✅ SANGAT BAIK: Interface kecil & spesifik per capability
public interface IPhysicalAttacker {
    int getAttackDamage();
    String getWeaponType();
    void attackTarget(BaseCharacter target);
}

public interface ISpellCaster {
    int getMana();
    int getMaxMana();
    int getSpellPower();
    void castSpell(BaseCharacter target, String spellName);
    void restoreMana(int amount);
}

public interface IHealer {
    void healTarget(BaseCharacter target);
    int getHealAmount();
}

// Setiap character implement HANYA interface yang dibutuhkan:
public class Warrior extends BaseCharacter implements IPhysicalAttacker {
    // Warrior hanya bisa attack fisik
}

public class Mage extends BaseCharacter 
    implements IPhysicalAttacker, ISpellCaster, IHealer {
    // Mage bisa: attack fisik (lemah), cast spell, heal
}

public class Archer extends BaseCharacter implements IPhysicalAttacker {
    // Archer hanya bisa attack fisik (dengan critical chance)
}

public class Thief extends BaseCharacter implements IPhysicalAttacker {
    // Thief hanya bisa attack fisik (dengan stealth)
}
```

**Keuntungan:**
- 🎯 Tidak ada "fat interface" yang paksa implement method tidak relevan
- 🎯 Fleksibilitas maksimal dalam composition capabilities
- 🎯 Type-safety: interface compiler akan warn jika ada capability mismatch

---

### 5. **D - Dependency Inversion Principle (DIP)** ✅
**Prinsip:** High-level modules harus depend pada **abstraction** (interface/abstract class), bukan low-level concrete implementations.

#### Implementasi dalam Proyek:
```java
// ❌ BURUK - Direct dependency pada concrete class:
public class Main {
    SqliteRepository repository = new SqliteRepository(...);  // Tight coupling!
}

// ✅ BAIK - Dependency pada abstraction:
public class Main {
    ICharacterRepository repository = new SqliteRepository(...);  // Loose coupling!
}

// Dependency Injection via Constructor:
public class SqliteRepository implements ICharacterRepository {
    private DatabaseConnection dbConnection;
    
    public SqliteRepository(DatabaseConnection dbConnection) {
        if (dbConnection == null) {
            throw new IllegalArgumentException("DatabaseConnection cannot be null!");
        }
        this.dbConnection = dbConnection;  // Injected!
    }
}
```

**Keuntungan:**
- 🔌 Mudah swap implementasi (SqliteRepository → PostgresRepository) tanpa ubah Main.java
- 🔌 Mudah di-test dengan mock objects
- 🔌 Loose coupling = fleksibilitas maksimal untuk future changes

---

## 🎯 Fitur Utama

✓ **4 Tipe Karakter** - Warrior, Mage, Archer, Thief (mudah menambah baru)  
✓ **Sistem Pertarungan** - Physical attack dengan damage calculation  
✓ **Sistem Magic** - Spell casting dengan mana management  
✓ **Sistem Healing** - Healing ability untuk support characters  
✓ **Database Persistence** - SQLite JDBC dengan CRUD operations  
✓ **Repository Pattern** - Abstraksi data access layer  
✓ **Dependency Injection** - Loose coupling & testable design  
✓ **Extension Points** - Mudah menambah character, ability, repository  

---

## 🗄️ Skema Database SQLite

Aplikasi membuat file `rpg_characters.db` secara otomatis dengan tabel berikut:

### Table: `characters`
| Kolom | Tipe | Keterangan |
|-------|------|-----------|
| id | INTEGER | Primary Key, Auto Increment |
| name | TEXT | Nama karakter |
| health | INTEGER | Health point saat ini |
| maxHealth | INTEGER | Health point maksimal |
| level | INTEGER | Level karakter |
| experience | INTEGER | Poin pengalaman |
| characterClass | TEXT | Tipe: Warrior/Mage/Archer/Thief |
| mana | INTEGER | Mana point (untuk spell caster) |
| maxMana | INTEGER | Mana point maksimal |
| criticalChance | INTEGER | Peluang critical hit (untuk archer) |

**Contoh Data:**
```
id | name    | health | maxHealth | level | experience | characterClass | mana | maxMana | criticalChance
1  | Aragorn | 150    | 150       | 10    | 0          | Warrior        | NULL | NULL    | NULL
2  | Gandalf | 80     | 80        | 12    | 0          | Mage           | 120  | 150     | NULL
3  | Legolas | 100    | 100       | 11    | 0          | Archer         | NULL | NULL    | 25
4  | Gimli   | 110    | 110       | 10    | 0          | Thief          | NULL | NULL    | NULL
```

---

## 📂 Struktur Direktori Proyek

```
MP07_SOLID/RPG/
│
├── src/
│   ├── model/                          # Package model/domain data
│   │   ├── BaseCharacter.java          # Kelas abstrak base semua karakter
│   │   ├── Warrior.java                # Implementasi Warrior
│   │   ├── Mage.java                   # Implementasi Mage (spell caster + healer)
│   │   ├── Archer.java                 # Implementasi Archer
│   │   ├── Thief.java                  # Implementasi Thief (tidak ada interface khusus)
│   │   ├── IPhysicalAttacker.java      # Interface untuk karakter dengan physical attack
│   │   ├── ISpellCaster.java           # Interface untuk karakter yang cast spell
│   │   ├── IHealer.java                # Interface untuk karakter yang bisa heal
│   │   ├── IAttacker.java              # (Deprecated) Legacy interface
│   │   └── IMagicUser.java             # (Deprecated) Legacy interface
│   │
│   ├── database/                       # Package JDBC & persistence
│   │   ├── DatabaseConnection.java     # JDBC connection handler
│   │   ├── ICharacterRepository.java   # Interface repository (DIP)
│   │   └── SqliteRepository.java       # Implementasi JDBC SQLite
│   │
│   └── driver/                         # Package entry point
│       └── Main.java                   # CLI entry point & orchestration
│
├── bin/                                # Compiled bytecode (auto-generated)
├── lib/                                # External libraries
│   └── sqlite-jdbc-3.43.0.0.jar       # SQLite JDBC driver
├── rpg_characters.db                   # Database file (auto-generated)
├── compile.sh                          # Bash compile script
├── run.sh                              # Bash run script
└── README.md                           # Dokumentasi ini
```

---

## ⚙️ Cara Setup, Compile & Run

### **Quick Start dengan Makefile**

Dari folder `MP07_SOLID`, cukup jalankan:

```cmd
REM Compile
make compile

REM Run program
make run

REM Clean build folder
make clean
```

---

### **Compile Manual (tanpa Makefile)**

Jika Makefile tidak tersedia, jalankan dari folder `MP07_SOLID`:

```cmd
REM Bersihkan build folder lama
if exist RPG\bin rmdir /s /q RPG\bin
mkdir RPG\bin

REM Compile dengan urutan: model -> database -> driver
echo Compiling model layer...
javac -d RPG\bin RPG\src\model\BaseCharacter.java
javac -cp RPG\bin -d RPG\bin RPG\src\model\I*.java
javac -cp RPG\bin -d RPG\bin RPG\src\model\Warrior.java RPG\src\model\Mage.java RPG\src\model\Archer.java RPG\src\model\Thief.java

echo Compiling database layer...
javac -cp RPG\bin -d RPG\bin RPG\src\database\*.java

echo Compiling driver layer...
javac -cp RPG\bin -d RPG\bin RPG\src\driver\Main.java

echo.
echo ✓ Compilation Complete!

REM Run
java -cp "RPG\bin;RPG\lib\sqlite-jdbc-3.43.0.0.jar" driver.Main
```

---

### **Setup SQLite JDBC Library** (First Time Only)

**Dari folder `MP07_SOLID`:**

```cmd
if not exist RPG\lib mkdir RPG\lib
cd RPG\lib
curl -L -o sqlite-jdbc-3.43.0.0.jar https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.43.0.0/sqlite-jdbc-3.43.0.0.jar
cd ..\..
```

---

## 🎮 Contoh Penggunaan Interaktif

Program ini memiliki menu interaktif yang memungkinkan pengguna untuk:
- Membuat karakter baru dengan tipe berbeda
- Melihat daftar semua karakter
- Melakukan aksi (attack, cast spell, heal)

### **Scenario 1: Membuat Karakter Baru**

**Input/Output:**
```
=== RPG Character Management ===
1. View Characters
2. Create New Character
3. Select Character to Act
4. Exit
Pilih menu: 2

=== Buat Karakter Baru ===
Pilih tipe karakter:
1. Knight (Physical Attacker)
2. Mage (Spell Caster + Healer)
3. Archer (Physical Attacker)
Pilih: 1

Masukkan nama karakter: Aragorn
Masukkan health: 150
Masukkan level: 10
[OK] Karakter berhasil dibuat dengan ID: 1

>>> Tekan Enter untuk kembali ke menu...
```

---

### **Scenario 2: Melihat Daftar Karakter**

**Input/Output:**
```
=== RPG Character Management ===
1. View Characters
2. Create New Character
3. Select Character to Act
4. Exit
Pilih menu: 1

=== Daftar Karakter ===
1. Aragorn (Warrior) - Lvl 10 - HP: 150/150
2. Gandalf (Mage) - Lvl 12 - HP: 80/80
3. Legolas (Archer) - Lvl 11 - HP: 100/100
4. Gimli (Thief) - Lvl 10 - HP: 110/110

>>> Tekan Enter untuk kembali ke menu...
```

---

### **Scenario 3: Warrior Menyerang Target**

**Input/Output:**
```
=== RPG Character Management ===
1. View Characters
2. Create New Character
3. Select Character to Act
4. Exit
Pilih menu: 3

=== Pilih Karakter untuk Bertindak ===
=== Daftar Karakter ===
1. Aragorn (Warrior) - Lvl 10 - HP: 150/150
2. Gandalf (Mage) - Lvl 12 - HP: 80/80
3. Legolas (Archer) - Lvl 11 - HP: 100/100
4. Gimli (Thief) - Lvl 10 - HP: 110/110

Pilih ID karakter: 1

=== Aragorn (HP: 150/150) ===
1. Attack
2. Cast Spell
3. Heal
4. Back
Pilih aksi: 1

=== Daftar Target ===
2. Gandalf (HP: 80/80)
3. Legolas (HP: 100/100)
4. Gimli (HP: 110/110)

Pilih target ID: 3

[OK] Aragorn menyerang Legolas
    Damage: 45
    Legolas HP: 55

>>> Tekan Enter untuk kembali ke menu...
```

**Penjelasan SOLID di sini:**
- **ISP**: Hanya Warrior yang implements `IPhysicalAttacker`, jadi method attack() hanya tersedia untuk karakter dengan kemampuan attack
- **LSP**: Baik Warrior, Archer, maupun Mage bisa melakukan attack karena semua implements interface yang sama
- **DIP**: Program depend pada `ICharacterRepository`, bukan concrete class `SqliteRepository`

---

### **Scenario 4: Mage Cast Spell dan Heal**

**Input/Output:**
```
=== RPG Character Management ===
1. View Characters
2. Create New Character
3. Select Character to Act
4. Exit
Pilih menu: 3

=== Pilih Karakter untuk Bertindak ===
=== Daftar Karakter ===
1. Aragorn (Warrior) - Lvl 10 - HP: 105/150
2. Gandalf (Mage) - Lvl 12 - HP: 80/80
3. Legolas (Archer) - Lvl 11 - HP: 55/100
4. Gimli (Thief) - Lvl 10 - HP: 110/110

Pilih ID karakter: 2

=== Gandalf (HP: 80/80) ===
1. Attack
2. Cast Spell
3. Heal
4. Back
Pilih aksi: 2

=== Daftar Target ===
1. Aragorn (HP: 105/150)
3. Legolas (HP: 55/100)
4. Gimli (HP: 110/110)

Pilih target ID: 1

Nama spell: Fireball

[OK] Gandalf cast Fireball to Aragorn
    Aragorn HP: 70

>>> Tekan Enter untuk kembali ke menu...

=== Gandalf (HP: 80/80) ===
1. Attack
2. Cast Spell
3. Heal
4. Back
Pilih aksi: 3

=== Daftar Target untuk Heal ===
1. Aragorn (HP: 70/150)
2. Gandalf (HP: 80/80)
3. Legolas (HP: 55/100)
4. Gimli (HP: 110/110)

Pilih target ID untuk heal: 1

[OK] Gandalf heal Aragorn
    Healed: 40
    Aragorn HP: 110

>>> Tekan Enter untuk kembali ke menu...
```

**Penjelasan SOLID di sini:**
- **ISP**: Hanya Mage yang implements `ISpellCaster` dan `IHealer`, jadi interface sesuai kemampuan
- **SRP**: Method cast spell dan heal terpisah (single responsibility)
- **OCP**: Mudah menambah spell baru tanpa modifikasi Mage.java

---

## 📊 Contoh Output Program

```
╔═══════════════════════════════════════════════════════════════╗
║    RPG CHARACTER MANAGEMENT - SOLID PRINCIPLES               ║
╚═══════════════════════════════════════════════════════════════╝

═ Setting up SQLite repository...
✓ Using SqliteRepository (JDBC)

═ Creating Characters:
  ✓ Aragorn (Warrior) - ID: 1
  ✓ Gandalf (Mage) - ID: 2
  ✓ Legolas (Archer) - ID: 3
  ✓ Gimli (Thief) - ID: 4

═ All Characters in Repository:
  ✓ Aragorn (Lvl 10) - Health: 150/150
  ✓ Gandalf (Lvl 12) - Health: 80/80
  ✓ Legolas (Lvl 11) - Health: 100/100
  ✓ Gimli (Lvl 10) - Health: 110/110

═ Finding Character:
  ✓ Found: Gandalf

═ Combat Demonstration:
  ✓ Aragorn attacks Legolas
    Damage dealt: 45
    Legolas health: 55

  ✓ Gandalf casts Fireball at Aragorn
    Aragorn health: 104

  ✓ Gandalf heals Aragorn
    Healed: 44
    Aragorn health: 148

═ Repository Statistics:
  ✓ Total characters: 4

╔═══════════════════════════════════════════════════════════════╗
║                 Program Completed                            ║
╚═══════════════════════════════════════════════════════════════╝
```

---

## 🔧 Verifikasi Database dengan DB Browser

Untuk melihat data di database secara visual:

1. **Download DB Browser for SQLite** dari https://sqlitebrowser.org/
2. **Buka aplikasi**, pilih `File > Open Database`
3. **Navigate** ke `c:\Users\user\Downloads\MP07_SOLID\RPG\rpg_characters.db`
4. **Tab "Browse Data"** untuk melihat isi tabel `characters`

---

## 📝 Cara Extend Project

### Menambah Character Baru (Paladin)

#### 1. Create Model
```java
// src/model/Paladin.java
public class Paladin extends BaseCharacter implements IPhysicalAttacker, IHealer {
    public Paladin(String name, int maxHealth, int level) {
        super(name, maxHealth, level);
    }
    
    @Override
    public void attackTarget(BaseCharacter target) {
        int damage = 40;
        target.takeDamage(damage);
    }
    
    @Override
    public void healTarget(BaseCharacter target) {
        int heal = 30;
        target.heal(heal);
    }
}
```

#### 2. Update SqliteRepository (add case in createCharacter method)
```java
case "Paladin" -> new Paladin(name, maxHealth, level);
```

#### 3. Use in Main.java
```java
BaseCharacter paladin = new Paladin("Uther", 140, 11);
repository.saveCharacter(paladin);
```

---

## ❓ Troubleshooting

### Error: "No suitable driver found for jdbc:sqlite..."
**Penyebab**: SQLite JDBC library belum di-download  
**Solusi**: Jalankan download script di langkah **Setup** → Download SQLite JDBC Library

### Error: "cannot find symbol class BaseCharacter"
**Penyebab**: Compilation order salah  
**Solusi**: Pastikan compile BaseCharacter dulu, baru interfaces, baru character classes

### Database file tidak muncul
**Penyebab**: Program tidak punya write permission di folder RPG  
**Solusi**: Pastikan folder RPG readable & writable (`chmod 755 RPG` di Linux)

---

## 📚 Referensi

- **SOLID Principles**: https://en.wikipedia.org/wiki/SOLID
- **Repository Pattern**: https://martinfowler.com/eaaCatalog/repository.html
- **JDBC Tutorial**: https://docs.oracle.com/javase/tutorial/jdbc/
- **SQLite JDBC**: https://github.com/xerial/sqlite-jdbc

---

**Dibuat untuk pembelajaran Java Menengah-Lanjut dengan fokus pada Design Patterns & Best Practices** ✨

Tanpa library → akan auto-use InMemoryRepository

---

## 📂 Struktur Proyek Lengkap

```
RPG/
├── src/
│   ├── model/
│   │   ├── BaseCharacter.java      # Abstract base class
│   │   ├── Warrior.java            # Physical attacker
│   │   ├── Mage.java               # Magic user & healer
│   │   ├── Archer.java             # Physical attacker + crit
│   │   ├── Thief.java              # Physical attacker + evasion
│   │   ├── IPhysicalAttacker.java  # ISP: Attack interface
│   │   ├── ISpellCaster.java       # ISP: Magic interface
│   │   ├── IHealer.java            # ISP: Healing interface
│   │   ├── IAttacker.java          # DEPRECATED
│   │   └── IMagicUser.java         # DEPRECATED
│   │
│   ├── database/
│   │   ├── ICharacterRepository.java      # DIP: Data access interface
│   │   ├── InMemoryRepository.java        # Testing implementation
│   │   ├── SqliteRepository.java          # Production implementation
│   │   └── DatabaseConnection.java        # SRP: Connection management
│   │
│   ├── driver/
│   │   ├── GameEngine.java         # SRP: Orchestration & Facade
│   │   ├── CombatSystem.java        # SRP: Combat logic
│   │   └── Main.java               # Entry point & demo
│   │
│   └── util/
│       └── CharacterPresenter.java  # SRP: Display logic
│
├── bin/                    # Compiled classes
├── compile.sh              # Build script
├── run.sh                  # Execute script
└── rpg_characters.db       # SQLite database (created on first run)

../
├── README.md                    # This file
├── SOLID_PRINCIPLES.md          # Detailed SOLID explanation
├── DATABASE_SETUP.md            # Database configuration guide
├── ARCHITECTURE.md              # System design & patterns
├── EXTENDING.md                 # How to add new features
└── PROJECT_SUMMARY.md           # Quick reference
```

## 🔐 Prinsip SOLID yang Diterapkan

### 1️⃣ Single Responsibility Principle (SRP)
Setiap kelas hanya punya **satu alasan untuk berubah**:
- `BaseCharacter` → Manage properti karakter
- `CombatSystem` → Handle logika pertarungan
- `GameLogger` → Handle output
- `CharacterRepository` → Handle penyimpanan

### 2️⃣ Open-Closed Principle (OCP)
**Terbuka** untuk ekstensi, **tertutup** untuk modifikasi:
- Mudah menambah karakter baru (extends BaseCharacter)
- Tidak perlu mengubah kode yang sudah ada

### 3️⃣ Liskov Substitution Principle (LSP)
Subclass dapat menggantikan superclass tanpa merusakan program:
- Semua karakter implement ICharacter dengan konsisten
- Dapat digunakan dimana pun BaseCharacter diharapkan

### 4️⃣ Interface Segregation Principle (ISP)
**Jangan buat satu interface besar "gemuk"**:
- `ICharacter` → Basic operations
- `IAttacker` → Attack operations
- `IMagicUser` → Magic operations
- `IHealable` → Healing operations

### 5️⃣ Dependency Inversion Principle (DIP)
Bergantung pada **abstraksi**, bukan pada implementasi konkret:
- `GameEngine` bergantung pada `IGameLogger`, bukan `GameLogger`
- `CombatSystem` bergantung pada `IAttacker`, bukan `Warrior`
- Mudah mengganti implementasi tanpa mengubah code

## 🚀 Cara Menjalankan

### 1. Compile Program
```bash
javac -d bin src/main/java/com/rpg/**/*.java
```

### 2. Jalankan Aplikasi
```bash
java -cp bin com.rpg.game.Main
```

### 3. Output yang Diharapkan
```
╔════════════════════════════════════════════════════════════════╗
║       SELAMAT DATANG DI RPG CHARACTER MANAGEMENT SYSTEM        ║
║                   IMPLEMENTASI SOLID PRINCIPLES                ║
╚════════════════════════════════════════════════════════════════╝

--- FASE 1: MEMBUAT KARAKTER ---

[HH:MM:SS] [SUCCESS] ✓ Karakter 'Aragorn' berhasil dibuat!
[HH:MM:SS] [SUCCESS] ✓ Karakter 'Gandalf' berhasil dibuat!
[HH:MM:SS] [SUCCESS] ✓ Karakter 'Legolas' berhasil dibuat!

--- FASE 2: DAFTAR KARAKTER ---

=== Daftar Karakter Tersimpan ===
  • Warrior - Aragorn (Lvl 10) - HP: 150/150 | Attack Power: 45
  • Mage - Gandalf (Lvl 12) - HP: 80/80 | Magic Power: 48 | Mana: 100/100
  • Archer - Legolas (Lvl 11) - HP: 100/100 | Attack Power: 53 | Crit Chance: 47%
================================

--- FASE 3: PERTARUNGAN ---

[HH:MM:SS] Aragorn melakukan Physical Attack ke Gandalf! Damage: 45
...
```

## 📝 Keterangan Kode

Setiap file Java dilengkapi dengan **komentar detail** menjelaskan:
- Prinsip SOLID mana yang diterapkan
- Alasan desain tersebut dipilih
- Keuntungan dari penerapan tersebut
- Contoh kesalahan yang dihindari

## 🔄 Ekstensi - Menambah Karakter Baru

Ingin menambah karakter baru seperti **Paladin**? Cukup:

1. Buat file `Paladin.java` di `src/main/java/com/rpg/character/`
2. Extend `BaseCharacter` dan implement interface yang sesuai:

```java
public class Paladin extends BaseCharacter 
    implements IAttacker, IHealable {
    
    @Override
    public int getAttackPower() {
        return 23 + (getLevel() * 2);
    }
    
    @Override
    public String getAttackType() {
        return "Holy Strike";
    }
    
    @Override
    public void attack(ICharacter target) {
        if (!isAlive()) return;
        target.takeDamage(getAttackPower());
    }
    
    @Override
    public void healAlly(ICharacter ally, int healAmount) {
        ally.heal(healAmount);
    }
    
    @Override
    public int getHealPower() {
        return 20 + (getLevel() * 2);
    }
}
```

3. Gunakan di Main.java:
```java
Paladin paladin = new Paladin("Boromir", 140, 11);
gameEngine.createCharacter(paladin);
```

**TIDAK PERLU mengubah** BaseCharacter, CombatSystem, GameEngine, atau file lain!

## 📚 File Dokumentasi

- **DOKUMENTASI_SOLID.md** - Penjelasan detail tentang setiap prinsip SOLID dengan contoh

## 💡 Poin Penting

### ✅ Apa yang Benar Diterapkan
1. Setiap kelas memiliki single responsibility yang jelas
2. Code terbuka untuk ekstensi tanpa modifikasi
3. Semua subclass dapat menggantikan parent class
4. Interface dipisah sesuai kebutuhan spesifik
5. Dependency injection dan loose coupling

### ❌ Kesalahan yang Dihindari
1. ~~Satu class yang mengurus segalanya~~
2. ~~Interface yang gemuk dengan banyak method~~
3. ~~Hard-coded dependencies~~
4. ~~Subclass yang mengubah behavior parent class secara drastis~~
5. ~~Kelas yang dipaksa implement method yang tidak digunakan~~

## 🎓 Learning Outcomes

Setelah mempelajari project ini, Anda akan mengerti:
- ✓ Mengapa SOLID principles penting
- ✓ Bagaimana menerapkan setiap principle secara praktis
- ✓ Trade-off antara kompleksitas dan fleksibilitas
- ✓ Cara menulis code yang maintainable dan scalable
- ✓ Design patterns yang mendukung SOLID

## 📖 Referensi

- **S.O.L.I.D** - Robert C. Martin (Uncle Bob)
- **Clean Code** - Robert C. Martin
- **Design Patterns** - Gang of Four

---

**Happy Coding! 🚀**
