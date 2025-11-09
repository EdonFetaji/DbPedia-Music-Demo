package homework.wbshw2.service;


import homework.wbshw2.SparqlClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MusicService {


    private final SparqlClient client;
    public MusicService(SparqlClient client) { this.client = client; }

    public List<Map<String,String>> songsByYear(int year, int limit, int offset) {

        String q = """
PREFIX dbr:   <http://dbpedia.org/resource/>
PREFIX dbo:   <http://dbpedia.org/ontology/>
PREFIX dbp:   <http://dbpedia.org/property/>
PREFIX rdfs:  <http://www.w3.org/2000/01/rdf-schema#>
PREFIX xsd:   <http://www.w3.org/2001/XMLSchema#>

SELECT DISTINCT ?song ?title ?artistName ?genreName ?pubDate
WHERE {
  VALUES ?type { dbo:Single dbo:MusicalWork dbo:Song }
  ?song a ?type .

  OPTIONAL { ?song rdfs:label ?title FILTER(lang(?title) = 'en') }

  OPTIONAL {
    ?song dbo:artist ?artist .
    OPTIONAL { ?artist rdfs:label ?artistName FILTER(lang(?artistName)='en') }
  }

  OPTIONAL {
    ?song dbo:genre ?g .
    OPTIONAL { ?g rdfs:label ?genreName FILTER(lang(?genreName)='en') }
  }

  OPTIONAL { ?song dbo:releaseDate ?d1 FILTER(datatype(?d1) = xsd:date) }
  OPTIONAL { ?song dbp:released   ?d2 FILTER(datatype(?d2) = xsd:date) }
  OPTIONAL { ?song dbo:releaseYear ?y FILTER(datatype(?y) = xsd:gYear || datatype(?y) = xsd:integer) }

  # normalise to one date without using UNDEF
  BIND( IF(BOUND(?y), xsd:date(CONCAT(STR(?y), "-01-01")), xsd:date("0001-01-01")) AS ?yDate )
  BIND( COALESCE(xsd:date(?d1), xsd:date(?d2), ?yDate) AS ?pubDate )
  FILTER( ?pubDate != xsd:date("0001-01-01") )

  FILTER( ?pubDate >= xsd:date(CONCAT("%YEAR%", "-01-01"))
       && ?pubDate <  xsd:date(CONCAT("%NEXT%", "-01-01")) )
}
ORDER BY ?title
LIMIT %LIMIT%
OFFSET %OFFSET%
""";

        q = q.replace("%YEAR%", String.valueOf(year))
                .replace("%NEXT%", String.valueOf(year + 1))
                .replace("%LIMIT%", String.valueOf(limit))
                .replace("%OFFSET%", String.valueOf(offset));

        return client.select(q);
    }

    // Q2: song details by IRI
    public List<Map<String,String>> songDetails(String songIri) {
        String q = """
      PREFIX dbo:  <http://dbpedia.org/ontology/>
      PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
      PREFIX foaf: <http://xmlns.com/foaf/0.1/>

      SELECT ?title ?artistName ?album ?albumTitle ?img ?abstract
      WHERE {
        VALUES ?song { <%s> }

        OPTIONAL { ?song rdfs:label ?title FILTER (lang(?title) = "en") }

        OPTIONAL {
          ?song dbo:artist ?artist .
          OPTIONAL { ?artist rdfs:label ?artistName FILTER (lang(?artistName) = "en") }
        }

        OPTIONAL { ?song dbo:album ?album .
                   OPTIONAL { ?album rdfs:label ?albumTitle FILTER (lang(?albumTitle) = "en") } }

        OPTIONAL { ?song dbo:thumbnail ?t1 }
        OPTIONAL { ?song foaf:depiction ?t2 }
        BIND(COALESCE(?t1, ?t2) AS ?img)

        OPTIONAL { ?song dbo:abstract ?abstract FILTER (lang(?abstract) = "en") }
      }
      """.formatted(songIri);
        return client.select(q);
    }

    // Q3: album tracks by IRI
    public List<Map<String,String>> albumTracks(String albumIri) {
        String q = """
      PREFIX dbo:  <http://dbpedia.org/ontology/>
      PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>

      SELECT DISTINCT ?track ?trackTitle
      WHERE {
        VALUES ?album { <%s> }

        { ?album dbo:track ?track }
        UNION
        { ?track a dbo:Song ; dbo:album ?album }

        OPTIONAL { ?track rdfs:label ?trackTitle FILTER (lang(?trackTitle) = "en") }
      }
      ORDER BY ?trackTitle
      """.formatted(albumIri);
        return client.select(q);
    }
}
