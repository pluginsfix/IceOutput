package pluginsfix.iceoutput.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OutputPolicyTest {
    @Test
    void suppressionFlagsReflectConfiguration() {
        OutputPolicy suppressAll = new OutputPolicy(true, true, true, true, true);
        assertThat(suppressAll.shouldSuppressAdvancement()).isTrue();
        assertThat(suppressAll.shouldSuppressJoin()).isTrue();
        assertThat(suppressAll.shouldSuppressQuit()).isTrue();
        assertThat(suppressAll.shouldSuppressDeath()).isTrue();

        OutputPolicy allowDeath = new OutputPolicy(true, true, true, false, false);
        assertThat(allowDeath.shouldSuppressAdvancement()).isTrue();
        assertThat(allowDeath.shouldSuppressDeath()).isFalse();
    }
}
