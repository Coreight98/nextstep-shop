package nextstep;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** 도메인 사이의 의존 방향을 문서가 아니라 테스트로 지킨다. */
class ArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("nextstep");

    @Test
    @DisplayName("도메인은 application 과 ui 를 모른다")
    void 도메인은_바깥을_모른다() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("..application..", "..ui..")
                .check(classes);
    }

    @Test
    @DisplayName("도메인은 스프링 웹을 모른다")
    void 도메인은_웹을_모른다() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage("org.springframework.web..")
                .check(classes);
    }

    @Test
    @DisplayName("ui 는 다른 모듈의 ui 를 모른다")
    void ui는_서로를_모른다() {
        slices().matching("nextstep.(*).ui")
                .should().notDependOnEachOther()
                .check(classes);
    }

    @Test
    @DisplayName("패키지 사이에 순환이 없다")
    void 순환_의존이_없다() {
        slices().matching("nextstep.(*).(*)")
                .should().beFreeOfCycles()
                .check(classes);
    }

    /**
     * 모듈 단위로 보면 order 와 coupon 이 서로를 안다.
     * CouponType.applyTo 가 OrderAmount 를 받아 할인된 OrderAmount 를 돌려주기 때문이다.
     * 받아들인 예외이므로 여기서 못박고, 다른 모듈이 order 를 되쓰면 깨지게 한다.
     */
    @Test
    @DisplayName("order 를 되쓰는 것은 coupon.domain 뿐이다")
    void order를_되쓰는_곳은_한_군데다() {
        noClasses().that().resideInAnyPackage("..member..", "..product..", "..common..")
                .or().resideInAnyPackage("nextstep.coupon.application..", "nextstep.coupon.infra..",
                        "nextstep.coupon.ui..")
                .should().dependOnClassesThat().resideInAPackage("nextstep.order..")
                .check(classes);
    }
}
