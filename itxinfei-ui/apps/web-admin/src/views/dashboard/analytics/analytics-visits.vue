<script lang="ts" setup>
import type { EchartsUIType } from '@vben/plugins/echarts';

import { onMounted, ref } from 'vue';

import { EchartsUI, useEcharts } from '@vben/plugins/echarts';

const chartRef = ref<EchartsUIType>();
const { renderEcharts } = useEcharts(chartRef);

onMounted(() => {
  renderEcharts({
    grid: {
      bottom: 0,
      containLabel: true,
      left: '1%',
      right: '1%',
      top: '2 %',
    },
    series: [
      {
        barMaxWidth: 28,
        data: [3000, 2000, 3333, 5000, 3200, 4200, 3200, 2100, 3000, 5100, 6000, 3200, 4800],
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: '#006ee6',
        },
        type: 'bar',
      },
    ],
    tooltip: {
      axisPointer: {
        lineStyle: {
          color: 'rgba(134, 134, 139, 0.4)',
          width: 1,
        },
      },
      trigger: 'axis',
    },
    xAxis: {
      axisLabel: {
        color: 'rgba(134, 134, 139, 0.9)',
      },
      axisLine: {
        lineStyle: { color: 'rgba(134, 134, 139, 0.18)' },
      },
      axisTick: {
        show: false,
      },
      data: Array.from({ length: 12 }).map((_item, index) => `${index + 1}月`),
      type: 'category',
    },
    yAxis: {
      axisLabel: {
        color: 'rgba(134, 134, 139, 0.9)',
      },
      axisLine: {
        show: false,
      },
      axisTick: {
        show: false,
      },
      max: 8000,
      splitLine: {
        lineStyle: { color: 'rgba(134, 134, 139, 0.18)', width: 1 },
      },
      splitNumber: 4,
      type: 'value',
    },
  });
});
</script>

<template>
  <EchartsUI ref="chartRef" />
</template>
