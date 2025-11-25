# PGRF1.2025.c05

Projekt pro cvičení ÚT 14:55 - 16:30.

## Úloha 3: Transformace a zobrazení drátového modelu 3D tělesa

Vytvořte program pro transformaci a zobrazení drátového modelu jednoduché grafické prostorové scény. Scéna MUSÍ být složená alespoň ze **TŘÍ** těles z každé skupiny, mimo cvičení (a nesmí být duplicitní).

### POVINNÉ

#### 1. TĚLESA

Scéna se musí skládat z alespoň **TŘÍ** těles z každé skupiny. Kromě objektů vytvořených na cvičení *(krychle, šipka nebo trojuhelník se nepočítají)*. Duplicitní tělesa se do hodnocení nepočítají.
- Všechny skupiny těles jsou k dispozici v souboru [3D Tělesa - Seznam.pdf](docs/3D%20Tělesa%20-%20Seznam.pdf)
- Pro jednotlivé objekty scény implementujte modelovací transformace:
    - **posunutí**,
    - **otočení**,
    - **změnu měřítka**,
- Objekt, který chci transformovat, by měl být vhodně označen - **aktivní selekce objektu**. Při kliknutí na objekt řešte změnu barvy drátového modelu, např. *žlutá*.
- Soustřeďte se na správné **ořezávání** jednotlivých hran zobrazovacím objemem, stačí tzv. přísné ořezání, tj. zahazování hran, které částečně leží mimo zobrazovací objem.

#### 2. KAMERA

- Implementujte pohledovou transformaci, tzv. **kameru**. (třída [Camera](src/transforms/Camera.java) v *transforms*)
- Implementujte **perspektivní** i **pravoúhlou** projekci, tzv. transformaci zobrazovacího modelu.
- Implementujte interaktivní ovládání _myší_ (rozhlížení) a _klávesnicí_:
    - ```WSAD``` – dopředu, dozadu, vlevo, vpravo,
    - ```QE``` - natočení doleva/doprava,
    - ```SHIFT``` - nahoru,
    - ```CTRL``` - dolů.

#### 3. ZOBRAZENÍ OSY *X, Y, Z*

Pro kontrolu projekce a ostatních transformací je vhodné **zobrazovat osy souřadnicového systému scény** jako objekt scény (tři barevné úsečky), transformovaný zvolenou projekční a pohledovou maticí, nikoli modelovací transformací.
- Osa X - Červená
- Osa Y - Zelená
- Osa Z - Modrá

#### 4. KUBIKY

Doplňte program pro vykreslení hladkých křivek (**Fergusonova**, **Bézierova** a **Coonsova** kubika) pomocí zadaných čtyř pevných řídících bodů.
- Použijte definice kubik pomocí matic!
- Koncové body umístěte ve význačných bodech zvoleného tělesa, například v protilehlých vrcholech krychle.
- Ostatní body umístěte tak, aby bylo vidět zakřivení křivky v prostoru.
- V případě ***parametrických*** křivek jde o implementaci specifických útvarů. Např. *Vivianiho křivka*, *Kuželová spirála*, *Butterfly curve* apod.

### BONUSY
#### Bonus 1
Vytvořte **animaci** v čase pro některá tělesa. Může se jednat o pohyb nebo u parametrických těles o změnu tvaru plochy.

#### Bonus 2
Doplňte program o zobrazení zadané parametrické plochy definované v kartézských, sférických nebo cylindrických souřadnicích. Lze využít i bikubické plochy v [*transforms*](https://gitlab.com/honza.vanek/transforms).
Může se jednat např. o *torus*, *helikoid*, *válcová plachta* apod.

---
### Hodnocení

Při hodnocení je kladen důraz na **funkčnost** programu pro libovolně zadané koncové body, na **přesnost** vykreslení a na kvalitu návrhu a čitelnost kódu. Kód vhodně rozdělte do rozhraní a tříd. **Kód očistěte** od ladicích či pokusných nefunkčních částí.

---
### Termín odevzdání
Do pátku **12.12.2025, 23:59**.

Odevzdávejte prostřednictvím BB (Olivy), před odevzdáním si znovu přečtěte pravidla odevzdávání semestrálních projektů a průběžných úloh (Viz níže).
Odevzdání úlohy si prosím nenechávejte na poslední chvíli!

---
### Pravidla odevzdání úloh

Projekty odevzdávejte prostřednictvím Blackboard (BB - Oliva):

    Kurz PGRF1 -> Úkoly -> Úloha 3 (klikněte na název úkolu)

- Veškeré soubory související s prací odevzdávejte zabalené v archivu ve formátu **zip** (případně rar, 7z, …).
    - Soubor pojmenujte ve tvaru **cviceni_prijmeni_jmeno.zip** bez ***diakritiky*** (např. c03_novak_vaclav.zip případně kf_novak_vaclav.zip).

    - Pokud nevíte číslo cvičení, které navštěvujete, podívejte se do [rozvrhu](https://fim.uhk.cz/rozvrhy/ttable.asp?identifier=KIKM%2FPGRF1&weeks=1-13&idtype=name&objectclass=module&periods=2-17&width=100).

Soubor bude obsahovat adresářovou strukturu. Příklad:

```
c0X_novak_vaclav.zip
│   
└───c0X_novak_vaclav
    │   README.md
    │
    └── src
    │   └─   ZDROJOVÉ
    │   └─    SOUBORY   
    │   └─   PROGRAMU
    │
    └── doc
        └─   PozadavkyPGRF1_Task3_2025.docx
```

- Jeden hlavní adresář pojmenovaný stejně jako soubor archivu (např. c03_novak_vaclav případně kf_novak_vaclav)

- Podadresář src obsahující zdrojové soubory *.java umístěné do adresářů podle definovaných package (struktura projektu v prostředí např. IntelliJ, Eclipse a pod.)

- Případně další podadresáře s přiloženými soubory např. doc, res, ...
- Pokud se vám podaří vygenerovat spustitelnou formu aplikace (jar, případně exe) umístěte ji do hlavního adresáře.

    - V žádném případě **nepřibalujte** adresář **bin** se soubory _*.class_.

    - Pokud aplikace vyžaduje další binární soubory (obrázky, data) ponechejte je tak, aby byly ve stejné relativní cestě vůči hlavnímu adresáři, jako je to ve vašem projektu. Tzn. ponechejte celou adresářovou strukturu projektu bez adresáře bin.

Před odevzdáním si vyzkoušejte rozbalení archivu a funkčnost odevzdávaného projektu.

- V případě složitějšího členění zdrojových kódů musí být z názvu jasné, která třída je aplikační.

- **Zdrojový kód** bude _logicky členěn, formátován_ a _strukturován_ a bude v rozumné míře _komentován_ s vhodně volenými názvy tříd, proměnných, metod atd. Je velmi doporučeno _použít funkci přeformátování_ zdrojového souboru.

- Případné komentáře či poznámky k implementaci uložte do textových souborů v hlavním adresáři (notes.txt, todo.txt, readme.md)

- Pokud je součástí zadání **vyplnění auto-evaluační tabulky** (tabulka požadavků), vyplňte splnění požadované funkcionality společně se způsobem ovládání a případně doplňte vámi doplněné funkce nad rámec zadání. Tabulku nahrajte do hlavního adresáře a zabalte do výsledného archivu.

- Na soubory umístěné mimo adresář (např. **c03_novak_vaclav**) **NEBUDE** brán zřetel.

- **Nepište poznámky** do formuláře pro odevzdání úloh v BB.