package ece651.FactorySimulator.Board.Path;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;

public class PhantomPath extends Path {
    @JsonProperty("construction_spot")
    private Coordinate constructionSpot;

    public PhantomPath() {
        super();
    }

    public PhantomPath(Path path) {
        super();
        this.startPoint = path.startPoint;
        this.endPoint = path.endPoint;
        this.path = path.path;
        this.constructionSpot = this.path.get(0);
    }


}
