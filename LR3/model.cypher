// Выполнить один раз в отдельной пустой базе. Каждый блок завершается точкой с запятой.
CREATE (artist1:Artist {name: "Queen"})
CREATE (album1:Album {title: "A Night at the Opera", year: 1975})
CREATE (playlist1:Playlist {title: "Для учёбы"})
CREATE (track1:Track {title: "Bohemian Rhapsody", duration: 354})
CREATE (track2:Track {title: "Love of My Life", duration: 219})
CREATE (artist2:Artist {name: "Eminem"})
CREATE (album2:Album {title: "The Eminem Show", year: 2002})
CREATE (playlist2:Playlist {title: "Тренировка"})
CREATE (track3:Track {title: "Lose Yourself", duration: 326})
CREATE (track4:Track {title: "Without Me", duration: 290})
CREATE (album1)-[:HAS_TRACK]->(track1)
CREATE (track1)-[:HAS_ARTIST]->(artist1)
CREATE (playlist1)-[:CONTAINS]->(track1)
CREATE (album1)-[:HAS_TRACK]->(track2)
CREATE (track2)-[:HAS_ARTIST]->(artist1)
CREATE (playlist1)-[:CONTAINS]->(track2)
CREATE (album2)-[:HAS_TRACK]->(track3)
CREATE (track3)-[:HAS_ARTIST]->(artist2)
CREATE (playlist2)-[:CONTAINS]->(track3)
CREATE (album2)-[:HAS_TRACK]->(track4)
CREATE (track4)-[:HAS_ARTIST]->(artist2)
CREATE (playlist2)-[:CONTAINS]->(track4);

MATCH (t:Track) WHERE t.duration > 240 SET t:LongTrack;
MATCH (a:Album)-[:HAS_TRACK]->(:Track)-[:HAS_ARTIST]->(art:Artist)
MERGE (art)-[:IS_AUTHOR_OF]->(a);
MATCH (t:LongTrack) RETURN t.title, t.duration ORDER BY t.duration DESC;
MATCH (ar:Artist)-[:IS_AUTHOR_OF]->(a:Album) RETURN ar.name, a.title;
MATCH (n)-[r]->(m) RETURN n,r,m;
