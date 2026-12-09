# FILE STRUCTURE MD

## 1. Sub systems
All sub systems must be under their own folder.
The manager of each sub system must be the only entry point to the sub system. The manager should not implement any logic, but let a business layer below it handle it.

## 2. Commands.
All commands connecting to a sub system must have their own folder within the sub system. Within this folder each command needs their own class.
All server commands must connect through the `CommandRegistrar.java class`.  
  
All commands must follow the template below:
```java
public class <Subfolder><Command>Command implements BasicCommand {

    // Constructor must be used to load the subsystems needed for the command.
    public <Subfolder><Command>Command() {
    }

    @Override
    public void execute(@NonNull CommandSourceStack stack, String[] args) {
        // No commands are allowed to implement logic. Commands responsibility is to send data down to the logic level.
    }

    // Return the permission needed for the command.
    @Override
    public String permission() {
        return "politico.config.reload";
    }
}
```

## 3. Folder structure.
All submodules are placed under src/main/java/me/user/politico.  
While database is placed in the same location, then it is *not* considered a submodule. Database is the connection between SQLite and the plugin.
### Submodule:
```
character/
├── commands/
│   └── CharacterCreateCommand.java
├── model/
│   └── Character.java
├── repository/
│   ├── CharacterRepositoryInterface.java
│   └── CharacterRepository.java
├── business/
│   ├── CharacterServiceInterface.java
│   └── CharacterService.java
├── dto/
│   └── CharacterDto.java
├── CharacterManagerInterface.java
└── CharacterManager.java
```
### Database
```
database/
├── DatabaseManager.java
├── DatabaseExecutor.java
├── TransactionManager.java
└── migration/
    └── ...
```