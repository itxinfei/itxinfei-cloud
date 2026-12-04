<script lang="ts" setup>
import type { EchartsUIType } from '@vben/plugins/echarts';

import { onMounted, ref } from 'vue';

import { EchartsUI, useEcharts } from '@vben/plugins/echarts';

const chartRef = ref<EchartsUIType>();
const { renderEcharts } = useEcharts(chartRef);

onMounted(() => {
  renderEcharts({
    legend: {
      bottom: 0,
      left: 'center',
      icon: 'circle',
    },
    series: [
      {
        animationDelay() {
          return Math.random() * 400;
        },
        animationEasing: 'exponentialInOut',
        animationType: 'scale',
        center: ['50%', '46%'],
        color: ['#cfd8e3', '#9fcbfa', '#5ba7f7', '#006ee6'],
        data: [
          { name: '订阅服务', value: 500 },
          { name: '定制开发', value: 310 },
          { name: '技术支持', value: 274 },
          { name: '运维托管', value: 400 },
        ].toSorted((a, b) => {
          return a.value - b.value;
        }),
        label: {
          show: false,
        },
        labelLine: {
          show: false,
        },
        name: '商业占比',
        radius: '72%',
        roseType: 'radius',
        type: 'pie',
      },
    ],

    tooltip: {
      trigger: 'item',
    },
  });
});
</script>

<template>
  <EchartsUI ref="chartRef" />
</template>
