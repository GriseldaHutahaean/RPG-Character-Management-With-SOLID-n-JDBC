package database;

import model.BaseCharacter;
import java.util.List;
import java.util.Optional;


public interface ICharacterRepository {
    
    int saveCharacter(BaseCharacter character);
    
    Optional<BaseCharacter> findCharacterById(int id);
   
    Optional<BaseCharacter> findCharacterByName(String name);
    
    List<BaseCharacter> findAllCharacters();
    
    boolean updateCharacter(BaseCharacter character);
    
    boolean deleteCharacter(int id);
    
    void deleteAll();

    int getCharacterCount();
}
