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
        areaStyle: { opacity: 0.12 },
        data: [
          111, 2000, 6000, 16_000, 33_333, 55_555, 64_000, 33_333, 18_000, 36_000, 70_000, 42_444, 23_222, 13_000, 8000,
          4000, 1200, 333, 222, 111,
        ],
        itemStyle: {
          color: '#006ee6',
        },
        lineStyle: {
          width: 2,
        },
        smooth: true,
        type: 'line',
      },
      {
        areaStyle: { opacity: 0.12 },
        data: [
          33, 66, 88, 333, 3333, 6200, 20_000, 3000, 1200, 13_000, 22_000, 11_000, 2221, 1201, 390, 198, 60, 30, 22, 11,
        ],
        itemStyle: {
          color: '#5ba7f7',
        },
        lineStyle: {
          width: 2,
        },
        smooth: true,
        type: 'line',
      },
    ],
    tooltip: {
      axisPointer: {
        lineStyle: {
          color: '#86868b',
          width: 1,
        },
      },
      trigger: 'axis',
    },
    // xAxis: {
    //   axisTick: {
    //     show: false,
    //   },
    //   boundaryGap: false,
    //   data: Array.from({ length: 18 }).map((_item, index) => `${index + 6}:00`),
    //   type: 'category',
    // },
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
      boundaryGap: false,
      data: Array.from({ length: 18 }).map((_item, index) => `${index + 6}:00`),
      type: 'category',
    },
    yAxis: [
      {
        axisLabel: {
          color: 'rgba(134, 134, 139, 0.9)',
        },
        axisLine: {
          show: false,
        },
        axisTick: {
          show: false,
        },
        max: 80_000,
        splitLine: {
          lineStyle: { color: 'rgba(134, 134, 139, 0.18)', width: 1 },
        },
        splitNumber: 4,
        type: 'value',
      },
    ],
  });
});
</script>

<template>
  <EchartsUI ref="chartRef" />
</template>
