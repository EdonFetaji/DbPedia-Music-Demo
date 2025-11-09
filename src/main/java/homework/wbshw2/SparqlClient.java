package homework.wbshw2;

import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;
import org.apache.jena.rdf.model.Literal;
import org.apache.jena.sparql.exec.http.QueryExecutionHTTP;   // ← NEW API
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SparqlClient {

    @Value("${app.sparql.endpoint:https://dbpedia.org/sparql}")
    private String endpoint;

    @Value("${app.sparql.timeoutMs:15000}")
    private int timeoutMs;

    public List<Map<String, String>> select(String sparql) {

        try (QueryExecution qexec = QueryExecutionHTTP
                .service(endpoint)                               // ← no QueryExecutionFactory
                .query(sparql)                                   //   pass the SPARQL string
                .param("default-graph-uri", "http://dbpedia.org")
                .timeout(timeoutMs)                              //   milliseconds
                .build()) {

            ResultSet rs = qexec.execSelect();
            List<Map<String, String>> rows = new ArrayList<>();

            while (rs.hasNext()) {
                QuerySolution sol = rs.next();
                Map<String, String> row = new LinkedHashMap<>();
                sol.varNames().forEachRemaining(v -> {
                    var n = sol.get(v);
                    row.put(v, n == null ? null : (n.isLiteral() ? ((Literal) n).getString() : n.toString()));
                });
                rows.add(row);
            }
            return rows;
        }
    }
}
