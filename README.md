<p align="center">
  <img src="https://raw.githubusercontent.com/sieunju/widget/develop/assets/widget_logo.png" alt="widgetLogo" width="300" />
</p>

> [![](https://jitpack.io/v/sieunju/widget.svg)](https://jitpack.io/#sieunju/widget)   
> Custom Compoent Ui Library. 😎

![AndroidMinSdkVersion](https://img.shields.io/badge/minSdkVersion-21-green.svg) ![AndroidTargetSdkVersion](https://img.shields.io/badge/targetSdkVersion-33-brightgreen.svg)

## Concept

- 외부 라이브러리를 사용하지 않고 최소한으로 구현   
(Minimize deployment without using external libraries)

## HowTo

- Project Gradle

```groovy
allprojects {
	    repositories {
		    ...
		    maven { url 'https://jitpack.io' }
	    }
}
```

- App Module Gradle

```groovy
dependencies {
    	implementation 'com.github.sieunju.widget:compose-ui:$latestVersion'
    	implementation 'com.github.sieunju.widget:gesture:$latestVersion'
    	implementation 'com.github.sieunju.widget:progress:$latestVersion'
    	implementation 'com.github.sieunju.widget:recyclerview:$latestVersion'
    	implementation 'com.github.sieunju.widget:tablayout:$latestVersion'
    	implementation 'com.github.sieunju.widget:view:$latestVersion'
}
```

## Example Screen
|CustomView|FlexibleImageEidtView|ProgressView|
|:--:|:--:|:--:|
|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_view.webp)|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_flexible.webp)|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_progress.webp)
|LineIndicator|TabLayout|ParallaxViewHolder|
|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_viewpager.webp)|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_tab_layout.webp)|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_parallax.webp)|
|SpecialGrid|Scroller|TranslationBehavior|
|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_special_grid_decoration.webp)|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_recyclerview_scroller.webp)|![](https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_translation_behavior.webp)|


## Compose

### BirthDatePicker

1900 ~ 2100년 범위의 휠 스타일 생년월일 선택기입니다. 월별 일수와 윤년을 반영합니다.

<img src="https://raw.githubusercontent.com/sieunju/widget/develop/assets/example_birth_date_picker.png" alt="BirthDatePicker" width="300" />

```kotlin
var date by remember { mutableStateOf(BirthDate(2000, 1, 1)) }
BirthDatePicker(date = date, onDateChange = { date = it })
```

스크롤할 때 항목마다 햅틱이 발생합니다. 끄려면 `hapticEnabled = false` 를 지정합니다.

위아래 화살표를 숨기려면 `showArrows = false` 를 지정합니다.

휠 하나만 필요하면 `VerticalWheelPicker` 를 사용합니다.

## 이슈 사항 (Material Libraries Conflict??)
- 혹시나 머티리얼을 사용하시거나 프로젝트에 사용중인 라이브러리랑 충돌이 일어나는 경우에는 아래와 같이 사용해주시면 됩니다. 🙇‍♂️
(this is soluction 😎)

- A.K.A exclude
```groovy
implementation("com.github.sieunju:widget:$lateversion") {
        exclude("com.google.android.material")
        exclude("androidx.appcompat:appcompat")
        exclude("androidx.constraintlayout")
    }
```

# Index

<details>
<summary><strong>View</strong></summary>

- [ProgressView](https://github.com/sieunju/widget/wiki/ProgressView)
- [CustomLayout](https://github.com/sieunju/widget/wiki/CustomLayout)
- [CustomTextView](https://github.com/sieunju/widget/wiki/CustomTextView)
- [FlexibleImageView](https://github.com/sieunju/widget/wiki/FlexibleImageView)
- [LinePagerTabLayout](https://github.com/sieunju/widget/wiki/LinePagerTabLayout)

</details>

<details>

<summary><strong>Coordinator.Behavior</strong></summary>

- [TranslationBehavior](https://github.com/sieunju/widget/wiki/TranslationBehavior)

</details>

<details>

<summary><strong>RecyclerView</strong></summary>

- [ParallaxView](https://github.com/sieunju/widget/wiki/ParallaxView)
- [CustomLinearScroller](https://github.com/sieunju/widget/wiki/CustomLinearScroller)

</details>

<details>

<summary><strong>ViewPager2</strong></summary>

- [LineIndicator](https://github.com/sieunju/widget/wiki/LineIndicator)
- [AutoScrollMediator](https://github.com/sieunju/widget/wiki/AutoScrollMediator)

</details>
