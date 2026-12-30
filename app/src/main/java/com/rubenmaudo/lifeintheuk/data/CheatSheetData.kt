package com.rubenmaudo.lifeintheuk.data

data class CheatSheetItem(
    val key: String,
    val value: String
)

data class CheatSheetSection(
    val title: String,
    val subtitle: String,
    val items: List<CheatSheetItem>
)

object CheatSheetData {
    val sections: List<CheatSheetSection> = listOf(
        CheatSheetSection(
            title = "UK Nations, Saints & Flowers",
            subtitle = "Patron saints, feast days, capitals & emblems",
            items = listOf(
                CheatSheetItem("England", "London · St George (23 Apr) · Rose · Church of England"),
                CheatSheetItem("Scotland", "Edinburgh · St Andrew (30 Nov, holiday) · Thistle · Presbyterian Church"),
                CheatSheetItem("Wales", "Cardiff · St David (1 Mar) · Daffodil · No established church"),
                CheatSheetItem("Northern Ireland", "Belfast · St Patrick (17 Mar, holiday) · Shamrock · No established church"),
                CheatSheetItem("Great Britain", "England, Scotland & Wales ONLY (excludes Northern Ireland)"),
                CheatSheetItem("Crown Dependencies", "Channel Islands & Isle of Man (linked to UK, NOT part of UK)"),
                CheatSheetItem("Overseas Territories", "St Helena, Falkland Islands, etc. (linked to UK, NOT part of UK)")
            )
        ),
        CheatSheetSection(
            title = "Key Legal Ages",
            subtitle = "Most frequently tested age thresholds",
            items = listOf(
                CheatSheetItem("10 – 17", "Youth Court (up to 3 specially trained magistrates or a District Judge)"),
                CheatSheetItem("16", "Ride a moped · Drink wine/beer with a meal in a restaurant with someone 18+ · Join NCS (16–17, optional)"),
                CheatSheetItem("17", "Drive a car or motorcycle (with valid licence, insurance & tax)"),
                CheatSheetItem("18", "Vote in UK General Elections · Buy alcohol/tobacco · Enter betting shops · Serve on a jury · Stand for public office / MP"),
                CheatSheetItem("70 (up to 75)", "Upper age limit for jury service (selected randomly from electoral register)")
            )
        ),
        CheatSheetSection(
            title = "Parliament, Assemblies & Courts",
            subtitle = "Key numbers & responsibilities",
            items = listOf(
                CheatSheetItem("General Elections", "Held at least every 5 years · By-election if an MP dies/resigns"),
                CheatSheetItem("Scottish Parliament", "129 MSPs · Proportional representation · Health, education, law"),
                CheatSheetItem("Welsh Senedd", "60 members · Proportional representation · Elected every 4 years (handbook)"),
                CheatSheetItem("NI Assembly", "90 MLAs · Proportional representation · Uses individual voter registration"),
                CheatSheetItem("Reserved (UK Gov)", "Defence, foreign affairs, immigration, taxation & social security"),
                CheatSheetItem("Jury Size", "12 members in England, Wales & NI · 15 members in Scotland"),
                CheatSheetItem("Minor Criminal Courts", "Magistrates' Court (E, W, NI) · Justice of the Peace Court (Scotland)"),
                CheatSheetItem("Small Claims Limit", "Up to £10,000 (England & Wales) · Up to £5,000 (Scotland & NI)"),
                CheatSheetItem("Cabinet Roles", "Home Secretary (crime, policing, immigration) · Chancellor (economy)"),
                CheatSheetItem("Hansard & Speaker", "Hansard = official Parliament reports · Speaker chairs House of Commons")
            )
        ),
        CheatSheetSection(
            title = "Essential Historical Dates",
            subtitle = "Chronological timeline for rapid review",
            items = listOf(
                CheatSheetItem("10,000 years ago", "Britain permanently separated from Europe by the Channel"),
                CheatSheetItem("6,000 years ago", "First farmers arrived from south-east Europe (Stone Age was hunter-gatherers)"),
                CheatSheetItem("55 BC / AD 43", "Julius Caesar's failed invasion (55 BC) · Emperor Claudius occupied Britain (AD 43)"),
                CheatSheetItem("AD 410", "Romans left Britain; invaded by Jutes, Angles & Saxons"),
                CheatSheetItem("1066", "Battle of Hastings · Norman Conquest (William the Conqueror) · Bayeux Tapestry & Domesday Book"),
                CheatSheetItem("1215", "Magna Carta signed — restricted the King's power"),
                CheatSheetItem("1314", "Battle of Bannockburn — Robert the Bruce defeated the English"),
                CheatSheetItem("1348", "The Black Death (Middle Ages) killed 1/3 of England, Scotland & Wales"),
                CheatSheetItem("1455", "Wars of the Roses began (House of Lancaster vs House of York)"),
                CheatSheetItem("1588", "English defeated the Spanish Armada under Queen Elizabeth I"),
                CheatSheetItem("1605", "Gunpowder Plot (5 November — Bonfire Night)"),
                CheatSheetItem("1642 / 1649", "English Civil War (Cavaliers vs Roundheads) · Charles I executed in 1649 → Commonwealth republic"),
                CheatSheetItem("1660 / 1666", "Restoration of Charles II (1660) · Great Fire of London (1666, Wren rebuilt St Paul's)"),
                CheatSheetItem("1679", "Habeas Corpus Act — every prisoner has a right to a court hearing"),
                CheatSheetItem("1688 / 1689", "Glorious Revolution (William of Orange) · Bill of Rights (1689) → constitutional monarchy"),
                CheatSheetItem("1690", "Battle of the Boyne — William of Orange defeated James II"),
                CheatSheetItem("1707", "Act of Union united England & Scotland into Kingdom of Great Britain"),
                CheatSheetItem("1745", "Bonnie Prince Charlie raised Highland clansmen in Scotland"),
                CheatSheetItem("1776", "13 North American colonies declared independence"),
                CheatSheetItem("1805 / 1815", "Battle of Trafalgar (Admiral Nelson died, 1805) · Battle of Waterloo (Wellington beat Napoleon, 1815)"),
                CheatSheetItem("1833 / 1847 / 1851", "Emancipation Act abolished slavery (1833) · Factories Act 10h limit (1847) · Great Exhibition at Crystal Palace (1851)"),
                CheatSheetItem("1899 – 1902", "Boer War in South Africa against Dutch settlers (Boers)"),
                CheatSheetItem("1914 – 1918", "First World War — ended 11:00 am on 11 November 1918"),
                CheatSheetItem("1918 / 1928", "Women 30+ got vote (1918) · Women 21+ got equal vote with men (1928)"),
                CheatSheetItem("1939 – 1945", "Second World War (Germany invaded Poland 1939 · Battle of Britain aerial battle 1940)"),
                CheatSheetItem("1944 / 1948 / 1949", "Butler Act free secondary education (1944) · NHS founded by Bevan (1948) · Ireland became a republic (1949)"),
                CheatSheetItem("1969 / 2020", "Voting age lowered to 18 (1969) · UK formally left the EU (31 Jan 2020)")
            )
        ),
        CheatSheetSection(
            title = "Kings, Queens & Key Figures",
            subtitle = "Who did what",
            items = listOf(
                CheatSheetItem("Boudicca", "Queen of the Iceni tribe who fought against the Romans"),
                CheatSheetItem("King Alfred the Great", "United Anglo-Saxon kingdoms to defeat the Vikings"),
                CheatSheetItem("Henry VIII", "Established the Church of England; united Wales with England"),
                CheatSheetItem("Elizabeth I", "Protestant queen; defeated Spanish Armada; balanced Catholics & Protestants"),
                CheatSheetItem("Mary, Queen of Scots", "Catholic; imprisoned 20 years and executed for plotting against Elizabeth I"),
                CheatSheetItem("James I (VI of Scotland)", "King James / Authorised Version of the Bible"),
                CheatSheetItem("Oliver Cromwell", "Lord Protector during the English republic (Commonwealth)"),
                CheatSheetItem("Sir Robert Walpole", "First British Prime Minister (1721–1742)"),
                CheatSheetItem("William Wilberforce", "MP & abolitionist who campaigned against the slave trade"),
                CheatSheetItem("Florence Nightingale", "Founder of modern nursing (Crimean War)"),
                CheatSheetItem("Emmeline Pankhurst", "Leader of the suffragettes (WSPU) fighting for women's vote"),
                CheatSheetItem("Winston Churchill", "WWII Prime Minister; voted Greatest Briton of all time (2002)"),
                CheatSheetItem("Clement Attlee", "Labour PM elected in 1945; created NHS & welfare state"),
                CheatSheetItem("Margaret Thatcher", "First female PM & longest-serving PM of the 20th century (1979–1990)")
            )
        ),
        CheatSheetSection(
            title = "Inventors, Arts & Sports",
            subtitle = "Science, literature, architecture & Olympians",
            items = listOf(
                CheatSheetItem("Sir Isaac Newton", "Gravity (Principia Mathematica) & white light spectrum"),
                CheatSheetItem("James Watt / Brunel", "Watt: steam power · Brunel: Great Western Railway, bridges & ships"),
                CheatSheetItem("Alexander Fleming", "Discovered penicillin (1928) · Edward Jenner: smallpox vaccine"),
                CheatSheetItem("1920s–1930s Tech", "John Logie Baird (TV) · Frank Whittle (jet engine) · Watson-Watt (radar) · Alan Turing (Turing machine)"),
                CheatSheetItem("Modern Science", "Ernest Rutherford (split the atom) · Francis Crick (DNA) · Tim Berners-Lee (WWW)"),
                CheatSheetItem("Architecture & Art", "Sir Christopher Wren (St Paul's) · Sir Edwin Lutyens (Cenotaph) · David Hockney (Pop Art) · Clarice Cliff (Art Deco ceramics)"),
                CheatSheetItem("Literature & Film", "Chaucer (Canterbury Tales) · Shakespeare (Stratford-upon-Avon) · Wordsworth (The Daffodils) · Conan Doyle (Sherlock) · Tolkien (LOTR) · Nick Park (Wallace & Gromit)"),
                CheatSheetItem("Sports Heroes", "Bobby Moore (1966 World Cup) · Roger Bannister (4-min mile) · Steve Redgrave (5 Olympic rowing golds) · Mary Peters (1972 gold) · Ellie Simmonds & Tanni Grey-Thompson (Paralympians)"),
                CheatSheetItem("Major Events", "UK Olympics: 1908, 1948, 2012 · Cricket: The Ashes · Rugby: Six Nations · Racing: Grand National (Aintree), Royal Ascot, Scottish Grand National (Ayr)")
            )
        ),
        CheatSheetSection(
            title = "Festivals & UK Currency",
            subtitle = "Calendar dates, traditions & money",
            items = listOf(
                CheatSheetItem("Lent / Easter", "Lent = 40 days before Easter · Easter = March/April (Good Friday = death of Jesus)"),
                CheatSheetItem("April Fool's / Halloween", "1 April (jokes until midday) · 31 October (Halloween)"),
                CheatSheetItem("Bonfire / Remembrance", "5 November (Bonfire Night) · 11 November (Remembrance Day at Cenotaph)"),
                CheatSheetItem("Christmas / Boxing Day", "24 Dec (Christmas Eve) · 25 Dec (Christmas Day) · 26 Dec (Boxing Day)"),
                CheatSheetItem("Hogmanay", "31 December (New Year's Eve in Scotland) · Song: Auld Lang Syne"),
                CheatSheetItem("Diwali / Eid al-Fitr", "Diwali (Festival of Lights — Hindus & Sikhs) · Eid al-Fitr (end of Ramadan)"),
                CheatSheetItem("UK Currency", "Pound Sterling (£) · Coins: 1p, 2p, 5p, 10p, 20p, 50p, £1, £2 (NO 25p) · Notes: £5, £10, £20, £50 (NO £25 or £100)")
            )
        )
    )
}
