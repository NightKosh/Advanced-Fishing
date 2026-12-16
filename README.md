# Advanced Fishing [![CurseForge](https://cf.way2muchnoise.eu/full_303541_downloads.svg)](https://www.curseforge.com/minecraft/mc-mods/advanced-fishing) [![CurseForge](https://cf.way2muchnoise.eu/versions/For%20MC_303541_all.svg)](https://www.curseforge.com/minecraft/mc-mods/advanced-fishing)

This mod adds new 75 fishes, blaze fishing rod, fishing tnt, crab pot, luck potion recipe, experience bottle recipe, new fishing enchantments and overrides fishing mechanics. All new and vanilla fishes can be caught only in own types of biomes, dimensions and liquids.

![advanced_fishing](https://github.com/user-attachments/assets/daff63c8-1043-4679-8103-b3d3341e8539)

## Potion recipes

![luck_potion](https://github.com/user-attachments/assets/756591be-1ade-4509-8075-3d4dae9ab025)


## Crafting recipes

![fish_recipes](https://github.com/user-attachments/assets/86962ad6-e753-4bc2-abff-e0d596bdc37f)
![fish_recipes](https://github.com/user-attachments/assets/f97f0c2a-d386-4a5b-aaae-fdb2e8f8bbb2)
![fish_recipes](https://github.com/user-attachments/assets/2419ba93-bf8b-467d-9bda-85cde5995472)
![fish_recipes](https://github.com/user-attachments/assets/f262f5ad-c80c-44ff-8ea3-fe064e3fee93)
![fish_recipes](https://github.com/user-attachments/assets/44d1e20e-2d96-4418-a18d-3298fd1676e8)
![fish_recipes](https://github.com/user-attachments/assets/9e011d79-fc0e-4ffa-b091-4f0b84f51ffd)


## Minecraft versions
"Master branch" contains mod sources for the latest version of the Minecraft I'm working on. Any previous versions contains in an own branches.

## Requirements
1. [NeoForge](https://neoforged.net/) (check "build.gradle" file to know required NeoForge version)
2. [Jdk 25.0.1](https://jdk.java.net/archive/) (do not forget to enable its support in your IDE)
3. [Gradle 9.2.1](https://gradle.org/releases/)


## Get started
1. Clone mod repository
2. Download NeoForge ~~and copy "gradlew.bat", "gradlew" files and "gradle" directory to mod folder(and any other files which may requires)~~
3. Download MDK from NeoForge
4. Import mod to your ide as "new Gradle project"

## Gradle commands
1. Running client
    ```
        gradlew runClient
    ```
2. Running Server
    ```
        gradlew runServer
    ```
3. Build mod as .jar file
    ```
        gradlew build
    ```
4. Run tests
    ```
        gradlew runGameTestServer
    ```

For more information, look at "minecraft NeoForge" README.txt file (it's not included to this repository) or [this link](https://docs.neoforged.net/)

## How to test:

1. To run GameTests:
    ```
        gradlew runGameTestServer
    ```
2. To run GameTests(in game command):
    ```
        /test runall
    ```
3. Nether bridge loot modification(in game command):
    ```
        /loot spawn ~ ~ ~ loot minecraft:chests/nether_bridge
    ```

## Useful commands

## Apply an enchantment on item:
1. Luminous float
    ```
        /enchant @s advanced_fishing:luminous_float 1
    ```
2. Infernal line
    ```
        /enchant @s advanced_fishing:infernal_line 1
    ```
3. Awakened Rod
    ```
        /enchant @s advanced_fishing:awakened_rod 1
    ``` 

## Apply cursed enchantment on item:
1. Curse of the abyss
    ```
        /enchant @s advanced_fishing:curse_of_the_abyss 1
    ``` 
2. Curse of false bite
    ```
        /enchant @s advanced_fishing:curse_of_false_bite 1
    ``` 
3. Curse of scorching line
    ```
        /enchant @s advanced_fishing:curse_of_scorching_line 1
    ``` 
4. Curse of Misfortune of the Sea
    ```
        /enchant @s advanced_fishing:curse_of_misfortune_of_the_sea 3
    ``` 
5. Curse of Still Waters
    ```
        /enchant @s advanced_fishing:curse_of_still_waters 3
    ``` 
