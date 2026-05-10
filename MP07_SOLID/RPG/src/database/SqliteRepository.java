package database;

import model.*;
import java.sql.*;
import java.util.*;

public class SqliteRepository implements ICharacterRepository {
    private DatabaseConnection dbConnection;
    private String tableName = "characters";
    
    public SqliteRepository(DatabaseConnection dbConnection) {
        if (dbConnection == null) {
            throw new IllegalArgumentException("DatabaseConnection cannot be null!");
        }
        this.dbConnection = dbConnection;
        initializeTable();
    }
    
    private void initializeTable() {
        String sql = "CREATE TABLE IF NOT EXISTS " + tableName + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL UNIQUE, " +
            "health INTEGER, maxHealth INTEGER, level INTEGER, " +
            "experience INTEGER, characterClass TEXT, mana INTEGER, maxMana INTEGER, " +
            "criticalChance INTEGER)";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("[ERROR] Table creation failed: " + e.getMessage());
        }
    }
    
    @Override
    public int saveCharacter(BaseCharacter character) {
        String sql = "INSERT INTO " + tableName + 
            "(name, health, maxHealth, level, experience, characterClass, mana, maxMana, criticalChance) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, character.getName());
            pstmt.setInt(2, character.getHealth());
            pstmt.setInt(3, character.getMaxHealth());
            pstmt.setInt(4, character.getLevel());
            pstmt.setInt(5, character.getExperience());
            pstmt.setString(6, character.getCharacterClass());
            pstmt.setInt(7, character instanceof ISpellCaster ? ((ISpellCaster) character).getMana() : 0);
            pstmt.setInt(8, character instanceof ISpellCaster ? ((ISpellCaster) character).getMaxMana() : 0);
            pstmt.setInt(9, character instanceof Archer ? ((Archer) character).getCriticalChance() : 0);
            
            pstmt.executeUpdate();
            
            // mendapatkn id yg baru saja disimpan
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    character.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Save failed: " + e.getMessage());
        }
        return -1;
    }
    
    @Override
    public Optional<BaseCharacter> findCharacterById(int id) {
        String sql = "SELECT * FROM " + tableName + " WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(createCharacter(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Find by ID failed: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<BaseCharacter> findCharacterByName(String name) {
        String sql = "SELECT * FROM " + tableName + " WHERE name = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(createCharacter(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Find by name failed: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    @Override
    public List<BaseCharacter> findAllCharacters() {
        List<BaseCharacter> characters = new ArrayList<>();
        String sql = "SELECT * FROM " + tableName;
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                characters.add(createCharacter(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Find all failed: " + e.getMessage());
        }
        return characters;
    }
    
    @Override
    public boolean updateCharacter(BaseCharacter character) {
        String sql = "UPDATE " + tableName + 
            " SET health = ?, maxHealth = ?, level = ?, experience = ?, mana = ?, maxMana = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, character.getHealth());
            pstmt.setInt(2, character.getMaxHealth());
            pstmt.setInt(3, character.getLevel());
            pstmt.setInt(4, character.getExperience());
            pstmt.setInt(5, character instanceof ISpellCaster ? ((ISpellCaster) character).getMana() : 0);
            pstmt.setInt(6, character instanceof ISpellCaster ? ((ISpellCaster) character).getMaxMana() : 0);
            pstmt.setInt(7, character.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Update failed: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean deleteCharacter(int id) {
        String sql = "DELETE FROM " + tableName + " WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Delete failed: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public void deleteAll() {
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM " + tableName);
        } catch (SQLException e) {
            System.err.println("[ERROR] Delete all failed: " + e.getMessage());
        }
    }
    
    @Override
    public int getCharacterCount() {
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[ERROR] Count failed: " + e.getMessage());
        }
        return 0;
    }
    
    private BaseCharacter createCharacter(ResultSet rs) throws SQLException {
        String className = rs.getString("characterClass");
        String name = rs.getString("name");
        int maxHealth = rs.getInt("maxHealth");
        int level = rs.getInt("level");
        
        BaseCharacter character = switch(className) {
            case "Warrior" -> new Warrior(name, maxHealth, level);
            case "Mage" -> new Mage(name, maxHealth, level);
            case "Archer" -> new Archer(name, maxHealth, level);
            case "Thief" -> new Thief(name, maxHealth, level);
            default -> new Warrior(name, maxHealth, level);
        };
        
        character.setId(rs.getInt("id"));
        character.setHealth(rs.getInt("health"));
        character.setExperience(rs.getInt("experience"));
        return character;
    }
}
