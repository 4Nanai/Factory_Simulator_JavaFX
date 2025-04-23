package ece651.FactorySimulator.TimeStamp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ISteppableTest {

    @Test
    void workWork() {
        ISteppable steppable = new ISteppable() {
            @Override
            public String getName() {
                return "TestSteppable";
            }

            @Override
            public void deliverResource(int GLOBAL_TIME) {
                // Custom implementation for testing
            }

            @Override
            public void resetDeliverable() {
                // Custom implementation for testing
            }

            @Override
            public void stopObserving() {
                // Custom implementation for testing
            }
        };
        assertDoesNotThrow(() -> steppable.workWork(1));
    }

    @Test
        void resetDeliverableDoesNothingByDefault() {
            ISteppable steppable = new ISteppable() {
                @Override
                public String getName() {
                    return "DefaultSteppable";
                }

                @Override
                public void deliverResource(int GLOBAL_TIME) {
                    // Custom implementation for testing
                }

                @Override
                public void stopObserving() {
                    // Custom implementation for testing
                }
            };
            assertDoesNotThrow(steppable::resetDeliverable);
        }

        @Test
        void resetDeliverableThrowsExceptionWhenOverridden() {
            ISteppable steppable = new ISteppable() {
                @Override
                public String getName() {
                    return "OverriddenSteppable";
                }

                @Override
                public void deliverResource(int GLOBAL_TIME) {
                    // Custom implementation for testing
                }

                @Override
                public void resetDeliverable() {
                    throw new IllegalStateException("Reset not allowed");
                }

                @Override
                public void stopObserving() {
                    // Custom implementation for testing
                }
            };
            assertThrows(IllegalStateException.class, steppable::resetDeliverable);
        }
}