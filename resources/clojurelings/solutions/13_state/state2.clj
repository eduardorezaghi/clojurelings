(ns clojurelings.state2
  (:require [clojure.test :refer [deftest is]]))

(defn make-non-neg-atom [initial]
  (atom initial :validator #(and (integer? %) (>= % 0))))

(defn record-transitions! [target-atom history-atom]
  (add-watch target-atom :recorder
             (fn [_ _ old-val new-val]
               (swap! history-atom conj [old-val new-val]))))

(deftest validators-and-watches-test
  (let [bal (make-non-neg-atom 100)
        history (atom [])]
    (record-transitions! bal history)
    (swap! bal - 40)
    (swap! bal + 15)
    (is (= 75 @bal))
    (is (thrown? IllegalStateException (swap! bal - 200)))
    (is (= 75 @bal))
    (is (= [[100 60] [60 75]] @history))))
