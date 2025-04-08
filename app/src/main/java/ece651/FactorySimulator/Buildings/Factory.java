package ece651.FactorySimulator.Buildings;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.Type;

import java.util.Objects;

public class Factory extends Building{

    @JsonProperty("type")
    // The type of the building
    protected String typeName;

    public Factory() {
        super();
    }

    public Factory(String factoryName, String typeName, Coordinate coordinate, FactorySimulationData data) {
        super();
        this.name = factoryName;
        this.typeName = typeName;
        this.row = coordinate.getRow();
        this.column = coordinate.getColumn();
        this.data = data;
    }

    /**
     * Gets the type name of the building.
     *
     * @return the type name of the building
     */
    @JsonGetter("type")
    public String getTypeName() {
        return this.typeName;
    }

    public Type getType() {
        if (data != null) {
            return data.getExactType(this.typeName);
        } else {
            throw new UnsupportedOperationException(
                    "Cannot call getType() on a Building that has not been rebuilt"
            );
        }
    }

    @Override
    public void accept(IPlaceableVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Factory factory = (Factory) o;
        return Objects.equals(typeName, factory.typeName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), typeName);
    }
}
