(ns clojurelings.destructuring1
  (:require [clojure.test :refer [deftest is]]))

(defn summarize-seq [[a b & more :as all]]
  {:first a
   :second b
   :rest-count (count more)
   :total (count all)})

(deftest sequential-destructuring-test
  (is (= {:first 10 :second 20 :rest-count 3 :total 5}
         (summarize-seq [10 20 30 40 50])))
  (is (= {:first :x :second nil :rest-count 0 :total 1}
         (summarize-seq [:x]))))
